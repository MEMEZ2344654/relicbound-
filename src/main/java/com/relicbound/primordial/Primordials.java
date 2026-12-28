package com.relicbound.primordial;

import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.armor.ModDataComponents;
import com.relicbound.config.ServerConfig;
import com.relicbound.item.ModItems;
import com.relicbound.particle.ModParticles;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.jspecify.annotations.Nullable;

/** Who may use primordial items, how strong they are, and what happens when one is found. */
public final class Primordials {
    /** Levels after the first at which the second and third power wake up. */
    private static final int LEVELS_PER_POWER = 5;
    private static final int DRAGON_LEVELS = 5;
    private static final float DRAGON_BONUS = 1.3F;
    private static final float DRAGON_PENALTY = 0.75F;
    public static final double DRAGON_COOLDOWN = 0.25;
    private static final float GOOD_PLACE = 1.25F;
    private static final float BAD_PLACE = 0.8F;
    public static final long DAY_TICKS = 24000L;
    private static final double PARAGON_POWER = 0.005;
    private static final double FOUND_XP = 2500.0;
    private static final int HIGH_UP = 120;
    private static final int DEEP_DOWN = 50;
    private static final int DARK_LIGHT = 4;

    private static final Map<PrimordialElement, TagKey<EntityType<?>>> CREATURES = new HashMap<>();

    static {
        for (PrimordialElement element : PrimordialElement.values()) {
            CREATURES.put(element, TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("relicbound", "element/" + element.getSerializedName())));
        }
    }

    /** Where each item was last seen, to notice copies. */
    private record Sighting(ItemStack stack, long tick, long copyTick) {
    }

    private static final Map<UUID, Sighting> SIGHTINGS = new HashMap<>();

    private Primordials() {
    }

    // --- Using them ------------------------------------------------------------------------------------------------

    /** The level a player needs for a power, from 0 to 2. Dragonborn wake their own element earlier. */
    public static int requiredLevel(Player player, PrimordialElement element, int power) {
        int level = ServerConfig.PRIMORDIAL_LEVEL.get() + power * LEVELS_PER_POWER - (resonates(player, element) ? DRAGON_LEVELS : 0);
        return Math.clamp(level, 1, PlayerProgress.MAX_LEVEL);
    }

    public static boolean isOwner(Player player, ItemStack stack) {
        PrimordialBond bond = PrimordialItem.bond(stack);
        return bond != null && (!ServerConfig.PRIMORDIAL_BOUND.get() || bond.owner().equals(player.getUUID()));
    }

    /** The element whose item a player holds and can use, or null. The main hand goes first. */
    public static @Nullable PrimordialElement held(Player player) {
        for (ItemStack stack : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
            if (stack.getItem() instanceof PrimordialItem item && isOwner(player, stack) && Progression.meetsLevel(player, requiredLevel(player, item.element(), 0))) {
                return item.element();
            }
        }
        return null;
    }

    public static void usePower(ServerPlayer player, ItemStack stack, int power) {
        if (!(stack.getItem() instanceof PrimordialItem item)) {
            return;
        }
        if (!isOwner(player, stack)) {
            AbilityCooldowns.tell(player, Component.translatable("gui.relicbound.primordial.not_yours"));
            return;
        }
        int needed = requiredLevel(player, item.element(), power);
        if (!Progression.meetsLevel(player, needed)) {
            AbilityCooldowns.tell(player, Component.translatable("gui.relicbound.race.needs_level", needed));
            return;
        }
        AbilityCooldowns.tryActivate(player, PrimordialPowers.of(item.element()).get(power), strength(player));
    }

    /** How strong the powers are: they grow quickly from level 40 to 50, and slowly from there. */
    static int strength(Player player) {
        int level = Progression.get(player).level();
        return Math.max(0, Math.min(level, 50) - 40) / 2 + Math.max(0, level - 50) / 10;
    }

    /** Whether the player is a dragonborn of the same element. */
    public static boolean resonates(Player player, PrimordialElement element) {
        return PrimordialElement.ofBlood(player) == element;
    }

    /** Whether a dragonborn holds the item of their own element. Their breath grows stronger too. */
    public static boolean isResonating(Player player) {
        PrimordialElement held = held(player);
        return held != null && resonates(player, held);
    }

    /** Multiplies all damage and healing of an element used by a player. */
    static float strength(ServerPlayer player, PrimordialElement element) {
        PrimordialElement blood = PrimordialElement.ofBlood(player);
        float dragon = blood == element ? DRAGON_BONUS : blood != null && element.beats() == blood ? DRAGON_PENALTY : 1.0F;
        int place = surroundings(player, element);
        return dragon * (place > 0 ? GOOD_PLACE : place < 0 ? BAD_PLACE : 1.0F) * (float) (1.0 + PARAGON_POWER * Progression.get(player).paragon())
            * ServerConfig.PRIMORDIAL_POWER.get().floatValue();
    }

    /** 1 where an element is at home, -1 where it fades, 0 everywhere else. */
    public static int surroundings(Player player, PrimordialElement element) {
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        boolean sky = level.canSeeSky(pos.above());
        boolean ultrawarm = level.dimension() == Level.NETHER;
        int light = level.getMaxLocalRawBrightness(pos);
        boolean sunny = sky && level.isBrightOutside() && !level.isRaining() && level.dimensionType().hasSkyLight();
        boolean dark = light <= DARK_LIGHT;
        return switch (element) {
            case EARTH -> !player.onGround() && level.noCollision(player, player.getBoundingBox().expandTowards(0.0, -3.0, 0.0)) ? -1 : !sky && pos.getY() < DEEP_DOWN ? 1 : 0;
            case FIRE -> player.isInWaterOrRain() ? -1 : ultrawarm || player.isInLava() ? 1 : 0;
            case WATER -> ultrawarm ? -1 : player.isInWaterOrRain() ? 1 : 0;
            case WIND -> !sky && pos.getY() < DEEP_DOWN ? -1 : pos.getY() >= HIGH_UP ? 1 : 0;
            case LIGHTNING -> player.isUnderWater() ? -1 : level.isThundering() ? 1 : 0;
            case DARK -> sunny ? -1 : dark || level.getBrightness(LightLayer.BLOCK, pos) <= DARK_LIGHT && level.isDarkOutside() ? 1 : 0;
            case LIGHT -> dark ? -1 : sunny ? 1 : 0;
        };
    }

    /** What something is made of: what it holds, what is in its blood, or what kind of creature it is. */
    public static @Nullable PrimordialElement elementOf(LivingEntity entity) {
        if (entity instanceof Player player) {
            PrimordialElement held = held(player);
            return held != null ? held : PrimordialElement.ofBlood(player);
        }
        for (PrimordialElement element : PrimordialElement.values()) {
            if (entity.getType().is(CREATURES.get(element))) {
                return element;
            }
        }
        return null;
    }

    // --- Finding them ----------------------------------------------------------------------------------------------

    /** Why a player cannot find an element, or null if they can. */
    public static @Nullable Component problem(ServerPlayer player, PrimordialElement element) {
        PrimordialLedger ledger = PrimordialLedger.get(player.level().getServer());
        if (!ServerConfig.PRIMORDIAL_ENABLED.get()) {
            return Component.translatable("gui.relicbound.primordial.silent");
        }
        if (ledger.has(player.getUUID(), element)) {
            return Component.translatable("gui.relicbound.primordial.has_one");
        }
        if (ServerConfig.PRIMORDIAL_UNIQUE.get() && ledger.isTaken(element)) {
            return Component.translatable("gui.relicbound.primordial.taken");
        }
        int level = requiredLevel(player, element, 0);
        return Progression.meetsLevel(player, level) ? null : Component.translatable("gui.relicbound.race.needs_level", level);
    }

    public static List<PrimordialElement> foundBy(ServerPlayer player) {
        PrimordialLedger ledger = PrimordialLedger.get(player.level().getServer());
        return Stream.of(PrimordialElement.values()).filter(element -> ledger.has(player.getUUID(), element)).toList();
    }

    /** Binds an item to a player. An older one of the same element stops being real. */
    public static ItemStack create(ServerPlayer player, PrimordialElement element) {
        ItemStack stack = new ItemStack(ModItems.primordial(element));
        bind(player, stack, element);
        return stack;
    }

    private static void bind(ServerPlayer player, ItemStack stack, PrimordialElement element) {
        MinecraftServer server = player.level().getServer();
        PrimordialBond bond = new PrimordialBond(UUID.randomUUID(), player.getUUID(), player.getGameProfile().name(), (int) (server.overworld().getDayTime() / DAY_TICKS) + 1);
        stack.set(ModDataComponents.PRIMORDIAL_BOND.get(), bond);
        PrimordialLedger.get(server).add(bond, element);
    }

    public static void give(ServerPlayer player, PrimordialElement element) {
        PrimordialLedger ledger = PrimordialLedger.get(player.level().getServer());
        ledger.sendHome(player.getUUID(), create(player, element));
        ledger.deliver(player);
    }

    /** Forgets what a player has found and failed. */
    public static void reset(ServerPlayer player) {
        PrimordialLedger.get(player.level().getServer()).reset(player.getUUID());
    }

    /** The great moment. The whole server hears of it. */
    public static void award(ServerPlayer player, PrimordialElement element) {
        ItemStack stack = create(player, element);
        Component name = stack.getHoverName();
        MinecraftServer server = player.level().getServer();
        PrimordialLedger.get(server).sendHome(player.getUUID(), stack);
        PrimordialLedger.get(server).deliver(player);

        ServerLevel level = player.level();
        for (int ring = 1; ring <= 4; ring++) {
            for (int point = 0; point < 40; point++) {
                double angle = Math.PI * 2.0 * point / 40.0;
                level.sendParticles(ModParticles.of(element), player.getX() + Math.cos(angle) * ring, player.getY() + 0.3 * ring, player.getZ() + Math.sin(angle) * ring, 1, 0.0, 0.2, 0.0, 0.02);
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(1.0), player.getZ(), 80, 0.4, 2.5, 0.4, 0.05);
        level.playSound(null, player.blockPosition(), ModSounds.PRIMORDIAL_FOUND.get(), SoundSource.PLAYERS, 4.0F, 1.0F);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 100, 40));
        player.connection.send(new ClientboundSetSubtitleTextPacket(element.text("found")));
        player.connection.send(new ClientboundSetTitleTextPacket(element.text("name").withColor(element.color())));
        server.getPlayerList().broadcastSystemMessage(
            Component.translatable("gui.relicbound.primordial.found", player.getDisplayName(), name).withStyle(ChatFormatting.BOLD), false);
        Progression.addXp(player, FOUND_XP);
        Progression.award(player, "primordial/" + element.getSerializedName());
        if (resonates(player, element)) {
            Progression.award(player, "primordial/dragon_blood");
            player.sendSystemMessage(element.text("dragon").withColor(element.color()));
        }
        if (foundBy(player).size() == PrimordialElement.values().length) {
            Progression.award(player, "primordial/all");
        }
    }

    // --- Keeping them real -----------------------------------------------------------------------------------------

    /** Runs every tick for each item in someone's inventory: binds new ones, ends copies, and sends stolen ones home. */
    static void check(ServerPlayer player, ItemStack stack, PrimordialElement element) {
        PrimordialBond bond = PrimordialItem.bond(stack);
        if (bond == null) {
            // Only commands and the creative inventory give out items like this.
            bind(player, stack, element);
            return;
        }
        MinecraftServer server = player.level().getServer();
        PrimordialLedger ledger = PrimordialLedger.get(server);
        if (!ledger.isReal(bond, element) || isCopy(bond, stack, server.getTickCount())) {
            stack.setCount(0);
            player.displayClientMessage(Component.translatable("gui.relicbound.primordial.dust").withStyle(ChatFormatting.GRAY), false);
            return;
        }
        if (ServerConfig.PRIMORDIAL_BOUND.get() && !bond.owner().equals(player.getUUID())) {
            ledger.sendHome(bond.owner(), stack);
            stack.setCount(0);
            player.displayClientMessage(Component.translatable("gui.relicbound.primordial.slips_away", bond.ownerName()).withStyle(ChatFormatting.GRAY), false);
        }
    }

    /** Seen twice in one tick, and in the tick before as well. Once could happen while an item changes its place. */
    private static boolean isCopy(PrimordialBond bond, ItemStack stack, long tick) {
        Sighting last = SIGHTINGS.get(bond.id());
        if (last == null || last.tick < tick) {
            SIGHTINGS.put(bond.id(), new Sighting(stack, tick, last == null ? Long.MIN_VALUE : last.copyTick));
            return false;
        }
        if (last.stack == stack) {
            return false;
        }
        SIGHTINGS.put(bond.id(), new Sighting(last.stack, tick, tick));
        return last.copyTick == tick - 1 || last.copyTick == tick;
    }

    static void forgetSightings() {
        SIGHTINGS.clear();
    }
}
