package com.relicbound.mastery;

import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.config.ServerConfig;
import com.relicbound.progression.ProgressionEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/** Turns fighting into mastery, and mastery into better fighting. */
public final class MasteryEvents {
    private static final int COMBO_STRIKES = 4;
    private static final int COMBO_TICKS = 80;
    private static final float FULL_STRIKE = 0.8F;
    private static final double XP_PER_DAMAGE = 0.25;
    private static final double MOST_XP_PER_HIT = 8.0;
    private static final double KILL_XP = 5.0;
    private static final double KILL_XP_PER_HEALTH = 0.15;
    private static final double MOST_KILL_XP = 30.0;
    private static final double BOSS_XP = 250.0;
    private static final double DUNGEON_XP = 150.0;
    /** Weaker enemies than this can be finished off. Bosses hold out longer. */
    private static final float FINISH_BELOW = 0.2F;
    private static final float FINISH_BOSS_BELOW = 0.06F;
    private static final float CRIT_DAMAGE = 0.5F;

    private static final class Fight {
        /** Whom the player is swinging at right now, and whether with full strength. */
        private @Nullable LivingEntity swingAt;
        private boolean full;
        private int strikes;
        private int lastStrike;
        private WeaponType weapon = WeaponType.FISTS;
    }

    private static final Map<ServerPlayer, Fight> FIGHTS = new WeakHashMap<>();
    /** What weapons do by themselves must not count as a strike again. */
    private static boolean busy;

    private MasteryEvents() {
    }

    public static void register() {
        AttackEntityEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity target) {
                Fight fight = fight(player);
                fight.swingAt = target;
                fight.full = player.getAttackStrengthScale(0.5F) >= FULL_STRIKE;
            }
            return false;
        });
        LivingHurtEvent.BUS.addListener(MasteryEvents::onHurt);
        LivingDamageEvent.BUS.addListener(MasteryEvents::onDamage);
        LivingDeathEvent.BUS.addListener(event -> {
            if (event.getSource().getEntity() instanceof ServerPlayer player && player != event.getEntity()) {
                onKill(player, event.getEntity(), event.getSource());
            }
        });
        ShieldBlockEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                onBlocked(player, event.getDamageSource(), event.getBlockedDamage());
            }
            return false;
        });
        TickEvent.PlayerTickEvent.Post.BUS.addListener(event -> {
            if (event.player() instanceof ServerPlayer player) {
                Masteries.tick(player);
            }
        });
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Masteries.save(player);
            }
        });
        PlayerEvent.SaveToFile.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Masteries.save(player);
            }
        });
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Masteries.sync(serverPlayer);
        }
    }

    private static Fight fight(ServerPlayer player) {
        return FIGHTS.computeIfAbsent(player, key -> new Fight());
    }

    /** The weapon behind an attack: the bow for an arrow, the hand for a blow. Null for magic and the like. */
    private static @Nullable WeaponType weapon(ServerPlayer player, DamageSource source) {
        ItemStack stack = source.getWeaponItem();
        if (source.getDirectEntity() instanceof AbstractArrow) {
            return stack == null || stack.isEmpty() ? null : WeaponType.of(stack);
        }
        return source.getDirectEntity() == player && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MACE_SMASH) || source.is(DamageTypes.SPEAR)) ? WeaponType.of(player.getMainHandItem()) : null;
    }

    private static void onHurt(LivingHurtEvent event) {
        if (!ServerConfig.MASTERY.get() || !(event.getSource().getEntity() instanceof ServerPlayer player) || player == event.getEntity()) {
            return;
        }
        WeaponType type = weapon(player, event.getSource());
        if (type == null) {
            return;
        }
        Mastery mastery = Masteries.get(player, type);
        float amount = event.getAmount() * (1.0F + mastery.damageBonus());
        if (player.getRandom().nextFloat() < mastery.critChance()) {
            amount *= 1.0F + CRIT_DAMAGE;
            player.level().sendParticles(ParticleTypes.CRIT, event.getEntity().getX(), event.getEntity().getY(0.6), event.getEntity().getZ(), 14, 0.3, 0.4, 0.3, 0.3);
        }
        event.setAmount(amount);
    }

    private static void onDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (busy || event.getAmount() <= 0.0F || !(event.getSource().getEntity() instanceof ServerPlayer player) || player == target) {
            return;
        }
        WeaponType type = weapon(player, event.getSource());
        if (type == null || !ServerConfig.MASTERY.get()) {
            return;
        }
        Masteries.addXp(player, type, Math.max(1.0, Math.min(MOST_XP_PER_HIT, Math.min(event.getAmount(), target.getHealth()) * XP_PER_DAMAGE)));
        Fight fight = fight(player);
        boolean shot = event.getSource().getDirectEntity() instanceof AbstractArrow;
        boolean strike = shot || fight.swingAt == target && fight.full;
        fight.swingAt = null;
        if (strike) {
            // The damage itself is not done yet, so everything else waits for the end of the tick.
            float left = target.getHealth() - event.getAmount();
            strike(player, target, type, fight, left, shot);
        }
    }

    private static void strike(ServerPlayer player, LivingEntity target, WeaponType type, Fight fight, float healthLeft, boolean shot) {
        Mastery mastery = Masteries.get(player, type);
        WeaponArts.Arts arts = WeaponArts.of(type);
        int power = Masteries.power(player, type);
        if (fight.weapon != type || player.tickCount - fight.lastStrike > COMBO_TICKS || player.tickCount < fight.lastStrike) {
            fight.strikes = 0;
        }
        if (shot && fight.lastStrike == player.tickCount) {
            // Many arrows at once count as one.
            return;
        }
        fight.weapon = type;
        fight.lastStrike = player.tickCount;
        fight.strikes++;

        boolean boss = target.getType().is(ProgressionEvents.BOSSES);
        if (mastery.has(Mastery.Reward.FINISHER) && !(target instanceof Player) && healthLeft > 0.0F && healthLeft < target.getMaxHealth() * (boss ? FINISH_BOSS_BELOW : FINISH_BELOW)
            && AbilityCooldowns.remaining(player, arts.finisher(), 0.0F) <= 0.0F) {
            AbilityCooldowns.start(player, arts.finisher());
            Masteries.count(player, type, Mastery.Challenge.ENDINGS);
            later(player, () -> {
                if (target.isAlive()) {
                    target.invulnerableTime = 0;
                    target.hurtServer(player.level(), player.damageSources().playerAttack(player), target.getMaxHealth() * 10.0F);
                }
                perform(player, arts.finisher(), power, target);
            });
        }
        if (mastery.has(Mastery.Reward.SNEAK) && player.isShiftKeyDown() && AbilityCooldowns.remaining(player, arts.sneak(), 0.0F) <= 0.0F) {
            AbilityCooldowns.start(player, arts.sneak());
            later(player, () -> perform(player, arts.sneak(), power, target));
        } else if (mastery.has(Mastery.Reward.COMBO) && fight.strikes >= COMBO_STRIKES) {
            fight.strikes = 0;
            Masteries.count(player, type, Mastery.Challenge.COMBOS);
            later(player, () -> perform(player, arts.combo(), power, target));
        }
    }

    private static void later(ServerPlayer player, Runnable action) {
        player.level().getServer().schedule(player.level().getServer().wrapRunnable(() -> {
            if (player.isAlive() && !player.hasDisconnected()) {
                action.run();
            }
        }));
    }

    private static void perform(ServerPlayer player, WeaponArt art, int power, LivingEntity target) {
        boolean before = busy;
        busy = true;
        try {
            // Whoever was just hit can be hit again by this.
            target.invulnerableTime = 0;
            art.perform(player, power, target);
        } finally {
            busy = before;
        }
    }

    private static void onKill(ServerPlayer player, LivingEntity dead, DamageSource source) {
        WeaponType type = weapon(player, source);
        if (type == null) {
            // Powers count for the weapon in hand, but less.
            type = WeaponType.heldBy(player);
            if (type != null && type != WeaponType.FISTS) {
                Masteries.addXp(player, type, KILL_XP / 2.0);
            }
            return;
        }
        boolean boss = dead.getType().is(ProgressionEvents.BOSSES);
        Masteries.addXp(player, type, boss ? BOSS_XP : Math.min(MOST_KILL_XP, KILL_XP + KILL_XP_PER_HEALTH * dead.getMaxHealth()));
        Masteries.count(player, type, Mastery.Challenge.KILLS);
        if (boss) {
            Masteries.count(player, type, Mastery.Challenge.BOSSES);
        }
    }

    private static void onBlocked(ServerPlayer player, DamageSource source, float damage) {
        if (!ServerConfig.MASTERY.get() || damage <= 0.0F || !(source.getEntity() instanceof LivingEntity attacker) || attacker == player) {
            return;
        }
        Masteries.addXp(player, WeaponType.SHIELD, Math.max(2.0, Math.min(MOST_XP_PER_HIT, damage)));
        if (!busy) {
            Fight fight = fight(player);
            strike(player, attacker, WeaponType.SHIELD, fight, attacker.getHealth(), false);
            if (fight.strikes > 0 && player.level() instanceof ServerLevel level) {
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.15F, 1.5F + 0.1F * fight.strikes);
            }
        }
    }

    /** Everyone in the group learns something about what they hold. */
    public static void onDungeonCleared(ServerPlayer player) {
        WeaponType type = WeaponType.of(player.getMainHandItem());
        Masteries.addXp(player, type == null || type == WeaponType.FISTS ? fight(player).weapon : type, DUNGEON_XP);
    }
}
