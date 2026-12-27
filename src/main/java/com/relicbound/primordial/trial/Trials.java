package com.relicbound.primordial.trial;

import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.config.ServerConfig;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialLedger;
import com.relicbound.primordial.Primordials;
import com.relicbound.realm.Realm;
import com.relicbound.sound.ModSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import org.jspecify.annotations.Nullable;

/**
 * The seven ways to a primordial item. Earth, Water and Wind have hidden altars, Fire is a very rare reward of the Nightmare foundry,
 * Lightning and Dark come to players on their own, and Light has to be called.
 */
public final class Trials {
    /** How often it is decided whether Lightning or Dark notices a player. */
    private static final int CHANCE_TICKS = 60;
    private static final int TICKS_PER_MINUTE = 1200;
    private static final long NIGHT_START = 13000L;
    private static final long NIGHT_END = 22000L;
    private static final int MOON_DAYS = 8;

    private static final Map<UUID, Trial> RUNNING = new HashMap<>();

    private Trials() {
    }

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(event -> {
            if (event.player() instanceof ServerPlayer player) {
                tick(player);
            }
        });
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && RUNNING.containsKey(player.getUUID())) {
                finish(player, false);
            }
        });
        PlayerInteractEvent.RightClickBlock.BUS.addListener(Trials::onUseBlock);
        EntityJoinLevelEvent.BUS.addListener(Trials::onEntityJoin);
        ServerStoppedEvent.BUS.addListener(Priority.HIGH, event -> {
            RUNNING.clear();
        });
    }

    /** What is left of a trial after a restart has to go. Returning true keeps it out. */
    private static boolean onEntityJoin(EntityJoinLevelEvent event) {
        return event.loadedFromDisk() && !event.getLevel().isClientSide() && event.getEntity().getTags().contains(Trial.MOB_TAG);
    }

    static @Nullable Trial of(ServerPlayer player) {
        return RUNNING.get(player.getUUID());
    }

    private static void tick(ServerPlayer player) {
        Trial trial = RUNNING.get(player.getUUID());
        if (trial != null) {
            Trial.Result result = trial.tick();
            if (result != Trial.Result.RUNNING) {
                finish(player, result == Trial.Result.WON);
            }
        } else if (player.tickCount % CHANCE_TICKS == 0 && player.isAlive() && player.gameMode().isSurvival()) {
            lookForChosen(player);
        }
    }

    private static void finish(ServerPlayer player, boolean won) {
        Trial trial = RUNNING.remove(player.getUUID());
        trial.end();
        if (won) {
            Primordials.award(player, trial.element);
            return;
        }
        PrimordialLedger.get(player.level().getServer()).failTrial(player, trial.element);
        player.sendSystemMessage(trial.element.text("failed").withColor(trial.element.color()));
        player.level().playSound(null, player.blockPosition(), ModSounds.PRIMORDIAL_FAILED.get(), SoundSource.PLAYERS, 1.5F, 1.0F);
    }

    /** Begins a trial at once, whether it is the right time and place or not. Only for administrators. Returns false if it needs an altar. */
    public static boolean force(ServerPlayer player, PrimordialElement element) {
        if (element == PrimordialElement.FIRE) {
            Primordials.award(player, element);
            return true;
        }
        BlockPos center = player.blockPosition();
        if (element == PrimordialElement.EARTH || element == PrimordialElement.LIGHT) {
            center = BlockPos.betweenClosedStream(center.offset(-10, -4, -10), center.offset(10, 4, 10)).map(BlockPos::immutable)
                .filter(pos -> element == PrimordialElement.LIGHT ? player.level().getBlockState(pos).is(Blocks.BEACON) : EarthTrial.isWhole(player, pos)).findFirst().orElse(null);
            if (center == null) {
                return false;
            }
        }
        if (RUNNING.containsKey(player.getUUID())) {
            finish(player, false);
        }
        begin(player, element, center);
        return true;
    }

    private static void begin(ServerPlayer player, PrimordialElement element, BlockPos center) {
        RUNNING.put(player.getUUID(), switch (element) {
            case EARTH -> new EarthTrial(player, center);
            case WATER -> new WaterTrial(player, center);
            case WIND -> new WindTrial(player, center);
            case LIGHTNING -> new LightningTrial(player, center);
            case DARK -> new DarkTrial(player, center);
            case LIGHT -> new LightTrial(player, center);
            case FIRE -> throw new IllegalArgumentException("Fire has no trial");
        });
        player.sendSystemMessage(element.text("begin").withColor(element.color()));
        player.level().playSound(null, player.blockPosition(), ModSounds.PRIMORDIAL_TRIAL.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
    }

    /** Why nothing answers a player right now, or null if the element listens. */
    private static @Nullable Component problem(ServerPlayer player, PrimordialElement element) {
        if (RUNNING.containsKey(player.getUUID())) {
            return Component.translatable("gui.relicbound.primordial.in_trial");
        }
        Component problem = Primordials.problem(player, element);
        if (problem != null) {
            return problem;
        }
        if (player.level().getDifficulty() == Difficulty.PEACEFUL) {
            return Component.translatable("gui.relicbound.monolith.peaceful");
        }
        long wait = (long) ServerConfig.PRIMORDIAL_RETRY.get() * TICKS_PER_MINUTE - PrimordialLedger.get(player.level().getServer()).ticksSinceFailure(player, element);
        return wait > 0 ? Component.translatable("gui.relicbound.primordial.resting", wait / TICKS_PER_MINUTE + 1) : null;
    }

    private static void refuse(ServerPlayer player, Component why) {
        AbilityCooldowns.tell(player, why.copy());
    }

    // --- Altars ----------------------------------------------------------------------------------------------------

    /** A player touched the altar of an element. */
    public static void onAltar(ServerPlayer player, PrimordialElement element, BlockPos pos) {
        if (RUNNING.containsKey(player.getUUID())) {
            return;
        }
        Component problem = problem(player, element);
        if (problem == null) {
            long time = player.level().getDayTime() % Primordials.DAY_TICKS;
            boolean fullMoon = player.level().getDayTime() / Primordials.DAY_TICKS % MOON_DAYS == 0;
            if (element == PrimordialElement.WATER && (time < NIGHT_START || time > NIGHT_END || !fullMoon)) {
                problem = element.text("wrong_time");
            } else if (element == PrimordialElement.EARTH && !EarthTrial.isWhole(player, pos)) {
                problem = element.text("broken");
            }
        }
        if (problem != null) {
            refuse(player, problem);
        } else {
            begin(player, element, pos);
        }
    }

    public static void onStone(ServerPlayer player, BlockPos pos) {
        if (RUNNING.get(player.getUUID()) instanceof EarthTrial trial) {
            trial.touch(pos);
        }
    }

    // --- Fire ------------------------------------------------------------------------------------------------------

    /** Called for everyone who beat the foundry on the highest difficulty. */
    public static void onNightmareFoundry(ServerPlayer player) {
        if (Primordials.problem(player, PrimordialElement.FIRE) == null && player.getRandom().nextDouble() < ServerConfig.PRIMORDIAL_FIRE_CHANCE.get()) {
            Primordials.award(player, PrimordialElement.FIRE);
        }
    }

    // --- Lightning and Dark ----------------------------------------------------------------------------------------

    private static void lookForChosen(ServerPlayer player) {
        Level level = player.level();
        if (level.dimension() == Level.OVERWORLD && level.isThundering() && level.canSeeSky(player.blockPosition().above())
            && player.getRandom().nextDouble() < ServerConfig.PRIMORDIAL_STORM_CHANCE.get() && problem(player, PrimordialElement.LIGHTNING) == null) {
            begin(player, PrimordialElement.LIGHTNING, player.blockPosition());
        } else if (Realm.of(level) == Realm.UMBRAL_EXPANSE && level.getBrightness(LightLayer.BLOCK, player.blockPosition()) == 0 && player.onGround()
            && player.getRandom().nextDouble() < ServerConfig.PRIMORDIAL_SHADOW_CHANCE.get() && DarkTrial.isAlone(player) && problem(player, PrimordialElement.DARK) == null) {
            begin(player, PrimordialElement.DARK, player.blockPosition());
        }
    }

    // --- Light -----------------------------------------------------------------------------------------------------

    /** A Nether Star, offered to a beacon close to the sky at midnight. Returning true keeps the beacon's own menu closed. */
    private static boolean onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND || !player.getMainHandItem().is(Items.NETHER_STAR)
            || !player.level().getBlockState(event.getPos()).is(Blocks.BEACON) || player.level().dimension() != Level.OVERWORLD || event.getPos().getY() < LightTrial.MIN_HEIGHT) {
            return false;
        }
        Component problem = problem(player, PrimordialElement.LIGHT);
        if (problem == null) {
            List<EntityType<?>> missing = LightTrial.missingBosses(player);
            MutableComponent text = null;
            if (!missing.isEmpty()) {
                text = Component.translatable("primordial.relicbound.light.unworthy", missing.size(), missing.getFirst().getDescription());
            } else if (!LightTrial.isMidnight(player.level()) || !player.level().canSeeSky(event.getPos().above())) {
                text = PrimordialElement.LIGHT.text("wrong_time");
            }
            problem = text;
        }
        if (problem != null) {
            refuse(player, problem);
        } else {
            player.getMainHandItem().consume(1, player);
            begin(player, PrimordialElement.LIGHT, event.getPos());
        }
        return true;
    }
}
