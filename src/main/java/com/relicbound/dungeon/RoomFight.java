package com.relicbound.dungeon;

import com.relicbound.boss.DungeonBoss;
import com.relicbound.entity.DungeonMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A fight going on in one room. It is not saved: after a restart, the fight starts over. */
final class RoomFight {
    enum Outcome {
        GOING_ON,
        WON,
        /** Nobody was left to fight, so the room waits for the next try. */
        ABANDONED
    }

    private static final int WAVE_DELAY = 30;
    private static final int ABANDONED_TICKS = 60;
    /** After this long, the last mobs glow, in case one got stuck somewhere. */
    private static final int GLOW_TICKS = 500;
    private static final int BASE_MOBS = 3;
    private static final float HEALTH_PER_EXTRA_PLAYER = 0.35F;
    private static final float BOSS_HEALTH_PER_EXTRA_PLAYER = 0.65F;

    private final DungeonRun run;
    private final DungeonRoom room;
    private final AABB area;
    private final List<UUID> mobs = new ArrayList<>();
    private int wave;
    private int ticksUntilWave = WAVE_DELAY;
    private int ticksInWave;
    private int ticksAlone;

    RoomFight(DungeonRun run, DungeonRoom room) {
        this.run = run;
        this.room = room;
        this.area = room.interior().move(run.origin());
    }

    private int waves() {
        return this.room.type() == DungeonRoom.Type.BOSS ? 1 : this.run.difficulty().waves();
    }

    List<ServerPlayer> fighters(ServerLevel level) {
        return level.getPlayers(player -> player.isAlive() && !player.isSpectator() && this.area.intersects(player.getBoundingBox()));
    }

    Outcome tick(ServerLevel level) {
        List<ServerPlayer> fighters = this.fighters(level);
        this.ticksAlone = fighters.isEmpty() ? this.ticksAlone + 1 : 0;
        // On Peaceful the game removes all monsters, which must not count as a win.
        if (this.ticksAlone > ABANDONED_TICKS || level.getDifficulty() == Difficulty.PEACEFUL) {
            this.removeMobs(level);
            return Outcome.ABANDONED;
        }
        if (this.ticksUntilWave > 0) {
            if (--this.ticksUntilWave == 0) {
                this.spawnWave(level, Math.max(1, fighters.size()));
                this.wave++;
                this.ticksInWave = 0;
            }
            return Outcome.GOING_ON;
        }
        if (++this.ticksInWave % 10 != 0) {
            return Outcome.GOING_ON;
        }
        List<LivingEntity> alive = this.mobs.stream().map(level::getEntity)
            .filter(entity -> entity instanceof LivingEntity living && living.isAlive()).map(LivingEntity.class::cast).toList();
        if (!alive.isEmpty()) {
            if (this.ticksInWave >= GLOW_TICKS && this.room.type() != DungeonRoom.Type.BOSS) {
                alive.forEach(mob -> mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40)));
            }
            return Outcome.GOING_ON;
        }
        if (this.wave < this.waves()) {
            this.ticksUntilWave = WAVE_DELAY;
            return Outcome.GOING_ON;
        }
        this.removeMobs(level);
        return Outcome.WON;
    }

    private void spawnWave(ServerLevel level, int players) {
        this.mobs.clear();
        DungeonDifficulty difficulty = this.run.difficulty();
        float health = difficulty.health() * (1.0F + (players - 1) * HEALTH_PER_EXTRA_PLAYER);
        if (this.room.type() == DungeonRoom.Type.BOSS) {
            float bossHealth = difficulty.health() * (1.0F + (players - 1) * BOSS_HEALTH_PER_EXTRA_PLAYER);
            Mob boss = DungeonMobs.spawn(level, this.run.type().boss(), this.room.center().above().offset(this.run.origin()), bossHealth, difficulty.damage(), false);
            if (boss instanceof DungeonBoss dungeonBoss) {
                dungeonBoss.setArena(this.area);
            }
            this.remember(level, boss);
            return;
        }
        int count = BASE_MOBS + difficulty.ordinal() + players - 1;
        for (int mob = 0; mob < count; mob++) {
            var types = this.run.type().mobs();
            this.remember(level, DungeonMobs.spawn(level, types.get(level.getRandom().nextInt(types.size())).get(), this.spawnPoint(level), health, difficulty.damage(), false));
        }
        if (this.room.type() == DungeonRoom.Type.ELITE && this.wave == this.waves() - 1) {
            // The last one listed is the dungeon's strongest.
            this.remember(level, DungeonMobs.spawn(level, this.run.type().mobs().getLast().get(), this.spawnPoint(level), health, difficulty.damage(), true));
        }
        level.playSound(null, this.room.center().offset(this.run.origin()), SoundEvents.TRIAL_SPAWNER_SPAWN_MOB, SoundSource.HOSTILE, 1.2F, 0.8F);
    }

    private void remember(ServerLevel level, @Nullable Mob mob) {
        if (mob != null) {
            this.mobs.add(mob.getUUID());
            Player target = level.getNearestPlayer(mob, 48.0);
            if (target != null && !target.isCreative()) {
                mob.setTarget(target);
            }
        }
    }

    /** A free spot on solid floor, away from players if there is one. */
    private BlockPos spawnPoint(ServerLevel level) {
        RandomSource random = level.getRandom();
        BlockPos center = this.room.center().offset(this.run.origin());
        int reach = this.room.radius() - 1;
        BlockPos found = center.above();
        for (int tries = 0; tries < 40; tries++) {
            BlockPos pos = center.offset(random.nextInt(reach * 2 + 1) - reach, 1, random.nextInt(reach * 2 + 1) - reach);
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()) && level.isEmptyBlock(pos.above(2))) {
                found = pos;
                if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 3.5, false) == null) {
                    return pos;
                }
            }
        }
        return found;
    }

    /** Also takes away what the boss called for help. */
    void removeMobs(ServerLevel level) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, this.area.inflate(2.0), DungeonMobs::belongsToDungeon)) {
            if (mob.isAlive()) {
                DungeonMobs.puff(level, mob);
                mob.discard();
            }
        }
        this.mobs.stream().map(level::getEntity).filter(entity -> entity != null && ((LivingEntity) entity).isAlive()).forEach(Entity::discard);
    }
}
