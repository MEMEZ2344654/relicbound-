package com.relicbound.soul;

import com.relicbound.config.ServerConfig;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.entity.ModEntities;
import com.relicbound.item.ModItems;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What happens to players who really die: their soul stays behind with what they carried, and they or their friends can bring it
 * back.
 */
public final class Souls {
    /** What a player lost in the tick they died, until the soul is made of it. */
    private static final class Remains {
        private final Vec3 place;
        private int experience;
        private int progression;
        private List<ItemStack> items = List.of();

        private Remains(Vec3 place) {
            this.place = place;
        }
    }

    private static final Map<UUID, Remains> DYING = new HashMap<>();
    /** Players who came back this tick. They cannot be moved before the game is done with them. */
    private static final Set<UUID> RESPAWNED = new HashSet<>();

    private Souls() {
    }

    // --- Losing one ------------------------------------------------------------------------------------------------

    /** A player is about to die, and nothing can stop it anymore. */
    static void onDeath(ServerPlayer player) {
        if (!ServerConfig.SOULS.get() || DungeonManager.isDungeon(player.level())) {
            return;
        }
        Remains remains = new Remains(new Vec3(player.getX(), Math.max(player.getY(), player.level().getMinY() + 3.0), player.getZ()));
        remains.progression = Progression.loseXp(player, ServerConfig.SOUL_XP.get());
        DYING.put(player.getUUID(), remains);
    }

    /** Takes the experience a dying player drops. Returns false if there is no soul for it. */
    static boolean keepExperience(ServerPlayer player) {
        Remains remains = DYING.get(player.getUUID());
        if (remains == null || !ServerConfig.SOULS_KEEP_ITEMS.get()) {
            return false;
        }
        remains.experience = totalExperience(player);
        return true;
    }

    /** Takes the items a dying player drops. Returns false if there is no soul for them. */
    static boolean keepItems(ServerPlayer player, List<ItemStack> items) {
        Remains remains = DYING.get(player.getUUID());
        if (remains == null || !ServerConfig.SOULS_KEEP_ITEMS.get()) {
            return false;
        }
        remains.items = items;
        return true;
    }

    /** Once everything has been dropped, the soul appears. */
    static void tick(MinecraftServer server) {
        if (!RESPAWNED.isEmpty()) {
            List<UUID> respawned = List.copyOf(RESPAWNED);
            RESPAWNED.clear();
            for (UUID id : respawned) {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player != null && player.isAlive()) {
                    returnToShrine(player);
                }
            }
        }
        if (DYING.isEmpty()) {
            return;
        }
        Map<UUID, Remains> dying = new HashMap<>(DYING);
        DYING.clear();
        dying.forEach((id, remains) -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null || player.isAlive() && remains.items.isEmpty() && remains.experience == 0) {
                // Something brought them back after all.
                if (player != null) {
                    Progression.returnXp(player, remains.progression);
                }
                return;
            }
            SoulLedger.Soul soul = new SoulLedger.Soul(UUID.randomUUID(), id, player.getGameProfile().name(), player.level().dimension(), remains.place, remains.experience, remains.progression, remains.items);
            SoulLedger.get(server).add(soul);
            appear(player.level(), soul);
        });
    }

    private static int totalExperience(ServerPlayer player) {
        int level = player.experienceLevel;
        double points = level <= 16 ? level * level + 6.0 * level : level <= 31 ? 2.5 * level * level - 40.5 * level + 360.0 : 4.5 * level * level - 162.5 * level + 2220.0;
        return (int) Math.min(Integer.MAX_VALUE / 2, points + player.experienceProgress * player.getXpNeededForNextLevel());
    }

    private static void appear(ServerLevel level, SoulLedger.Soul soul) {
        PlayerSoul entity = new PlayerSoul(ModEntities.PLAYER_SOUL.get(), level);
        entity.setSoul(soul);
        level.addFreshEntity(entity);
        level.playSound(null, entity.blockPosition(), ModSounds.SOUL_LOST.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
    }

    // --- Getting it back -------------------------------------------------------------------------------------------

    /** Gives a player everything that is in one of their souls. */
    public static boolean claim(ServerPlayer owner, UUID id) {
        SoulLedger ledger = SoulLedger.get(owner.level().getServer());
        SoulLedger.Soul found = ledger.find(id);
        if (found == null || !owner.isAlive() || !found.owner().equals(owner.getUUID())) {
            return false;
        }
        SoulLedger.Soul soul = ledger.take(id);
        Progression.returnXp(owner, soul.progression());
        owner.giveExperiencePoints(soul.experience());
        for (ItemStack stack : soul.items()) {
            ItemStack left = stack.copy();
            if (!owner.getInventory().add(left) || !left.isEmpty()) {
                ItemEntity drop = new ItemEntity(owner.level(), owner.getX(), owner.getY(0.5), owner.getZ(), left);
                drop.setNoPickUpDelay();
                drop.setUnlimitedLifetime();
                owner.level().addFreshEntity(drop);
            }
        }
        owner.level().sendParticles(ParticleTypes.SCULK_SOUL, owner.getX(), owner.getY(0.6), owner.getZ(), 40, 0.4, 0.8, 0.4, 0.05);
        owner.level().playSound(null, owner.blockPosition(), ModSounds.SOUL_FOUND.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        owner.displayClientMessage(Component.translatable("gui.relicbound.soul.claimed").withStyle(ChatFormatting.AQUA), true);
        Progression.award(owner, "soul/soul_found");
        return true;
    }

    /** Calls the last lost soul of a player to them, wherever it is. */
    public static boolean recall(ServerPlayer owner) {
        SoulLedger.Soul soul = SoulLedger.get(owner.level().getServer()).latest(owner.getUUID());
        return soul != null && claim(owner, soul.id());
    }

    public static int recallAll(ServerPlayer owner) {
        int count = 0;
        while (recall(owner)) {
            count++;
        }
        return count;
    }

    /** Sends a soul back to its owner on behalf of a friend. */
    static boolean sendBack(ServerPlayer friend, SoulLedger.Soul soul) {
        ServerPlayer owner = friend.level().getServer().getPlayerList().getPlayer(soul.owner());
        if (owner == null || !owner.isAlive()) {
            friend.displayClientMessage(Component.translatable("gui.relicbound.soul.owner_" + (owner == null ? "away" : "dead"), soul.name()).withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!claim(owner, soul.id())) {
            return false;
        }
        owner.sendSystemMessage(Component.translatable("gui.relicbound.soul.sent_back", friend.getDisplayName()).withStyle(ChatFormatting.AQUA));
        friend.displayClientMessage(Component.translatable("gui.relicbound.soul.freed", soul.name()).withStyle(ChatFormatting.AQUA), true);
        if (friend != owner) {
            friend.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SOUL_FRAGMENT.get()));
        }
        return true;
    }

    /**
     * Brings a dead player back to life where their soul is. Only works while they have not come back by themselves.
     *
     * @param health share of their health
     */
    static boolean raise(ServerPlayer helper, SoulLedger.Soul soul, float health) {
        MinecraftServer server = helper.level().getServer();
        ServerPlayer dead = server.getPlayerList().getPlayer(soul.owner());
        ServerLevel level = server.getLevel(soul.dimension());
        if (dead == null || dead.isAlive() || level == null || SoulLedger.get(server).find(soul.id()) == null) {
            return false;
        }
        dead.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
        ServerPlayer risen = server.getPlayerList().getPlayer(soul.owner());
        // They come back here, not at their shrine.
        RESPAWNED.remove(soul.owner());
        if (risen == null || !risen.isAlive()) {
            return false;
        }
        risen.teleportTo(level, soul.place().x, soul.place().y, soul.place().z, Set.of(), risen.getYRot(), risen.getXRot(), true);
        risen.setHealth(Math.max(1.0F, risen.getMaxHealth() * health));
        risen.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 3));
        risen.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0));
        claim(risen, soul.id());
        Downed.shineUp(risen, true);
        Progression.award(risen, "soul/raised");
        Progression.award(helper, "soul/helping_hand");
        return true;
    }

    // --- Shrines ---------------------------------------------------------------------------------------------------

    static void onRespawn(ServerPlayer player) {
        RESPAWNED.add(player.getUUID());
    }

    static void clear() {
        DYING.clear();
        RESPAWNED.clear();
    }

    /** Players bound to a charged shrine come back there. */
    private static void returnToShrine(ServerPlayer player) {
        SoulLedger ledger = SoulLedger.get(player.level().getServer());
        GlobalPos shrine = ledger.shrine(player.getUUID());
        ServerLevel level = shrine == null ? null : player.level().getServer().getLevel(shrine.dimension());
        if (level == null) {
            return;
        }
        level.getChunk(shrine.pos());
        BlockState state = level.getBlockState(shrine.pos());
        if (!(state.getBlock() instanceof ResurrectionShrineBlock)) {
            ledger.bind(player.getUUID(), null);
            player.sendSystemMessage(Component.translatable("gui.relicbound.shrine.gone").withStyle(ChatFormatting.GRAY));
            return;
        }
        BlockPos spot = freeSpot(level, shrine.pos(), player);
        if (state.getValue(ResurrectionShrineBlock.CHARGES) <= 0 || spot == null) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.shrine.no_power").withStyle(ChatFormatting.GRAY));
            return;
        }
        level.setBlockAndUpdate(shrine.pos(), state.setValue(ResurrectionShrineBlock.CHARGES, state.getValue(ResurrectionShrineBlock.CHARGES) - 1));
        player.teleportTo(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 2));
        Downed.shineUp(player, true);
    }

    private static @Nullable BlockPos freeSpot(ServerLevel level, BlockPos shrine, ServerPlayer player) {
        List<BlockPos> spots = new ArrayList<>();
        BlockPos.betweenClosed(shrine.offset(-2, -1, -2), shrine.offset(2, 1, 2)).forEach(pos -> spots.add(pos.immutable()));
        return spots.stream().filter(pos -> !pos.equals(shrine) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                && level.noCollision(player.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(pos))))
            .min(Comparator.comparingDouble(pos -> pos.distSqr(shrine))).orElse(null);
    }
}
