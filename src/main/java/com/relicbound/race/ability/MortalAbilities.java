package com.relicbound.race.ability;

import com.relicbound.ability.AbilityCooldowns;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

import static com.relicbound.race.ability.RacialAbility.aimedAt;
import static com.relicbound.race.ability.RacialAbility.at;
import static com.relicbound.race.ability.RacialAbility.blink;
import static com.relicbound.race.ability.RacialAbility.burst;
import static com.relicbound.race.ability.RacialAbility.effect;
import static com.relicbound.race.ability.RacialAbility.enemies;
import static com.relicbound.race.ability.RacialAbility.enemiesAt;
import static com.relicbound.race.ability.RacialAbility.enemiesInFront;
import static com.relicbound.race.ability.RacialAbility.friends;
import static com.relicbound.race.ability.RacialAbility.leap;
import static com.relicbound.race.ability.RacialAbility.line;
import static com.relicbound.race.ability.RacialAbility.lookTarget;
import static com.relicbound.race.ability.RacialAbility.magic;
import static com.relicbound.race.ability.RacialAbility.push;
import static com.relicbound.race.ability.RacialAbility.ring;
import static com.relicbound.race.ability.RacialAbility.sound;
import static com.relicbound.race.ability.RacialAbility.strike;

/** Abilities of humans, elves, dwarves and other peoples of the land. */
final class MortalAbilities {
    private MortalAbilities() {
    }

    static void register(Consumer<RacialAbility> register) {
        register.accept(new RacialAbility("rally", 30, MortalAbilities::rally));
        register.accept(new RacialAbility("unbroken", 60, MortalAbilities::unbroken));
        register.accept(new RacialAbility("limit_break", 110, MortalAbilities::limitBreak));
        register.accept(new RacialAbility("windstep", 12, MortalAbilities::windstep));
        register.accept(new RacialAbility("moonlit_volley", 26, MortalAbilities::moonlitVolley));
        register.accept(new RacialAbility("spirit_arrows", 45, MortalAbilities::spiritArrows));
        register.accept(new RacialAbility("shadow_veil", 28, MortalAbilities::shadowVeil));
        register.accept(new RacialAbility("venom_fan", 20, MortalAbilities::venomFan));
        register.accept(new RacialAbility("dance_of_shadows", 50, MortalAbilities::danceOfShadows));
        register.accept(new RacialAbility("stone_stance", 32, MortalAbilities::stoneStance));
        register.accept(new RacialAbility("earthbreaker", 24, MortalAbilities::earthbreaker));
        register.accept(new RacialAbility("anvil_of_the_ancestors", 75, MortalAbilities::anvilOfTheAncestors));
        register.accept(new RacialAbility("war_cry", 30, MortalAbilities::warCry));
        register.accept(new RacialAbility("bone_crusher", 18, MortalAbilities::boneCrusher));
        register.accept(new RacialAbility("blood_rage", 80, MortalAbilities::bloodRage));
        register.accept(new RacialAbility("dirty_trick", 14, MortalAbilities::dirtyTrick));
        register.accept(new RacialAbility("scrap_bomb", 20, MortalAbilities::scrapBomb));
        register.accept(new RacialAbility("royal_decree", 75, MortalAbilities::royalDecree));
        register.accept(new RacialAbility("pounce", 10, MortalAbilities::pounce));
        register.accept(new RacialAbility("feral_howl", 35, MortalAbilities::feralHowl));
        register.accept(new RacialAbility("primal_fury", 70, MortalAbilities::primalFury));
    }

    private static boolean rally(ServerPlayer player, int power) {
        for (Player friend : friends(player, 12.0)) {
            effect(player, friend, MobEffects.STRENGTH, 160 + 20 * power, 0);
            effect(player, friend, MobEffects.SPEED, 160 + 20 * power, 0);
            at(player, ParticleTypes.WAX_ON, friend.position().add(0.0, 1.0, 0.0), 12, 0.5);
        }
        sound(player, SoundEvents.RAID_HORN, 1.4F);
        return true;
    }

    private static boolean unbroken(ServerPlayer player, int power) {
        if (player.getHealth() >= player.getMaxHealth()) {
            return false;
        }
        player.heal(player.getMaxHealth() * (0.25F + 0.02F * power));
        player.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL).toList()
            .forEach(player::removeEffect);
        burst(player, ParticleTypes.HEART, 1.2, 10);
        sound(player, SoundEvents.PLAYER_LEVELUP, 1.4F);
        return true;
    }

    private static boolean limitBreak(ServerPlayer player, int power) {
        effect(player, player, MobEffects.STRENGTH, 200, 1);
        effect(player, player, MobEffects.SPEED, 200, 1);
        effect(player, player, MobEffects.RESISTANCE, 200, 0);
        AbilityCooldowns.refreshAll(player, "limit_break");
        burst(player, ParticleTypes.END_ROD, 1.5, 60);
        ring(player, ParticleTypes.END_ROD, player.position(), 2.5);
        sound(player, SoundEvents.BEACON_POWER_SELECT, 1.2F);
        return true;
    }

    private static boolean windstep(ServerPlayer player, int power) {
        Vec3 look = player.getLookAngle();
        leap(player, new Vec3(look.x, Math.clamp(look.y, -0.2, 0.35), look.z).normalize().scale(1.4).add(0.0, 0.2, 0.0));
        effect(player, player, MobEffects.SPEED, 60 + 10 * power, 1);
        burst(player, ParticleTypes.CHERRY_LEAVES, 1.5, 24);
        sound(player, SoundEvents.BREEZE_JUMP, 1.4F);
        return true;
    }

    private static boolean moonlitVolley(ServerPlayer player, int power) {
        Vec3 center = lookTarget(player, 26.0);
        int arrows = 10 + 2 * power;
        for (int index = 0; index < arrows; index++) {
            Arrow arrow = new Arrow(player.level(), player, new ItemStack(Items.ARROW), player.getMainHandItem().is(Items.BOW) ? player.getMainHandItem().copy() : new ItemStack(Items.BOW));
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = Math.sqrt(player.getRandom().nextDouble()) * 3.5;
            arrow.setPos(center.x + Math.cos(angle) * distance, center.y + 9.0 + index * 0.35, center.z + Math.sin(angle) * distance);
            arrow.shoot(0.0, -1.0, 0.0, 1.6F, 0.0F);
            arrow.setBaseDamage(2.0 + 0.25 * power);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            player.level().addFreshEntity(arrow);
        }
        ring(player, ParticleTypes.END_ROD, center, 3.5);
        sound(player, SoundEvents.ARROW_SHOOT, 0.7F);
        return true;
    }

    private static boolean spiritArrows(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemies(player, 20.0).stream().filter(player::hasLineOfSight).limit(6).toList();
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity target : targets) {
            Vec3 hit = target.getBoundingBox().getCenter();
            line(player, new DustParticleOptions(0x9DFFE0, 1.1F), player.getEyePosition().subtract(0.0, 0.3, 0.0), hit);
            magic(player, target, 9.0F + 2.0F * power);
            effect(player, target, MobEffects.GLOWING, 100, 0);
            at(player, ParticleTypes.END_ROD, hit, 14, 0.3);
        }
        sound(player, SoundEvents.ILLUSIONER_CAST_SPELL, 1.5F);
        return true;
    }

    private static boolean shadowVeil(ServerPlayer player, int power) {
        effect(player, player, MobEffects.INVISIBILITY, 100 + 15 * power, 0);
        effect(player, player, MobEffects.SPEED, 100 + 15 * power, 0);
        player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24.0), mob -> mob.getTarget() == player).forEach(mob -> mob.setTarget(null));
        burst(player, ParticleTypes.LARGE_SMOKE, 1.5, 40);
        sound(player, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.8F);
        return true;
    }

    private static boolean venomFan(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemiesInFront(player, 8.0, 0.5);
        targets.forEach(target -> {
            strike(player, target, 5.0F + power);
            effect(player, target, MobEffects.POISON, 100 + 20 * power, 1);
        });
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        for (int blade = -4; blade <= 4; blade++) {
            line(player, new DustParticleOptions(0x7BD13A, 0.9F), player.getEyePosition().subtract(0.0, 0.4, 0.0), player.getEyePosition().add(facing.yRot(blade * 0.22F).scale(7.0)).subtract(0.0, 0.4, 0.0));
        }
        sound(player, SoundEvents.TRIDENT_THROW, 1.4F);
        return true;
    }

    private static boolean danceOfShadows(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemies(player, 12.0).stream().filter(player::hasLineOfSight).limit(6).toList();
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity target : targets) {
            line(player, ParticleTypes.SMOKE, player.position().add(0.0, 1.0, 0.0), target.getBoundingBox().getCenter());
            Vec3 behind = target.position().subtract(Vec3.directionFromRotation(0.0F, target.getYRot()).scale(1.4));
            blink(player, behind);
            strike(player, target, 10.0F + 2.0F * power);
            at(player, ParticleTypes.SWEEP_ATTACK, target.getBoundingBox().getCenter(), 2, 0.3);
        }
        effect(player, player, MobEffects.INVISIBILITY, 40, 0);
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F);
        return true;
    }

    private static boolean stoneStance(ServerPlayer player, int power) {
        effect(player, player, MobEffects.RESISTANCE, 120 + 15 * power, 1);
        effect(player, player, MobEffects.ABSORPTION, 200, 1 + power / 4);
        effect(player, player, MobEffects.SLOWNESS, 60, 0);
        burst(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), 1.5, 60);
        sound(player, SoundEvents.DEEPSLATE_PLACE, 0.6F);
        return true;
    }

    private static boolean earthbreaker(ServerPlayer player, int power) {
        for (LivingEntity target : enemiesInFront(player, 7.5, 0.2)) {
            strike(player, target, 7.0F + 1.5F * power);
            effect(player, target, MobEffects.SLOWNESS, 60, 2);
            push(target, player.position(), 0.3, 0.55);
        }
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        for (int step = 1; step < 8; step++) {
            Vec3 spot = player.position().add(facing.scale(step)).add(0.0, 0.3, 0.0);
            player.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), spot.x, spot.y, spot.z, 22, step * 0.28, 0.2, step * 0.28, 0.2);
        }
        sound(player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.7F);
        return true;
    }

    private static boolean anvilOfTheAncestors(ServerPlayer player, int power) {
        Vec3 center = lookTarget(player, 14.0);
        ring(player, new DustParticleOptions(0xFFB24A, 1.4F), center, 4.0);
        LastingEffects.start(player, "anvil_of_the_ancestors", 12, 12, owner -> {
            for (LivingEntity target : enemiesAt(owner, center, 4.0)) {
                strike(owner, target, 16.0F + 3.0F * power);
                effect(owner, target, MobEffects.WEAKNESS, 120, 1);
                push(target, center, 0.5, 0.5);
            }
            at(owner, ParticleTypes.LAVA, center, 40, 1.6);
            at(owner, ParticleTypes.CRIT, center.add(0.0, 0.6, 0.0), 90, 1.8);
            owner.level().playSound(null, BlockPos.containing(center), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 2.0F, 0.6F);
        });
        // The ancestors also look after what the player wears and holds.
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isDamaged()) {
                stack.setDamageValue(Math.max(0, stack.getDamageValue() - stack.getMaxDamage() / 10));
            }
        }
        sound(player, SoundEvents.ANVIL_USE, 0.8F);
        return true;
    }

    private static boolean warCry(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemies(player, 9.0);
        targets.forEach(target -> {
            effect(player, target, MobEffects.WEAKNESS, 120 + 15 * power, 0);
            push(target, player.position(), 0.5, 0.15);
        });
        effect(player, player, MobEffects.STRENGTH, 140 + 15 * power, 0);
        burst(player, ParticleTypes.ANGRY_VILLAGER, 3.0, 20);
        sound(player, SoundEvents.RAVAGER_ROAR, 1.0F);
        return true;
    }

    private static boolean boneCrusher(ServerPlayer player, int power) {
        LivingEntity target = aimedAt(player, 4.5);
        if (target == null) {
            return false;
        }
        float armor = target.getArmorValue();
        strike(player, target, 12.0F + 2.0F * power + armor * 0.5F);
        effect(player, target, MobEffects.SLOWNESS, 60, 3);
        push(target, player.position(), 1.1, 0.35);
        at(player, ParticleTypes.EXPLOSION, target.getBoundingBox().getCenter(), 2, 0.2);
        sound(player, SoundEvents.MACE_SMASH_GROUND, 0.6F);
        return true;
    }

    private static boolean bloodRage(ServerPlayer player, int power) {
        int ticks = 160 + 10 * power;
        effect(player, player, MobEffects.STRENGTH, ticks, 1);
        effect(player, player, MobEffects.SPEED, ticks, 0);
        LastingEffects.start(player, "blood_rage", ticks, 20, owner -> {
            List<LivingEntity> targets = enemies(owner, 3.5);
            targets.forEach(target -> strike(owner, target, 3.0F + 0.5F * power));
            owner.heal(Math.min(3, targets.size()) * 1.0F);
            burst(owner, new DustParticleOptions(0xC01828, 1.3F), 2.0, 16);
        });
        sound(player, SoundEvents.RAVAGER_ROAR, 0.6F);
        return true;
    }

    private static boolean dirtyTrick(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemiesInFront(player, 5.5, 0.3);
        if (targets.isEmpty()) {
            return false;
        }
        targets.forEach(target -> {
            effect(player, target, MobEffects.BLINDNESS, 60 + 10 * power, 0);
            effect(player, target, MobEffects.SLOWNESS, 60 + 10 * power, 1);
            if (target instanceof Mob mob) {
                mob.setTarget(null);
            }
        });
        Vec3 front = player.position().add(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(2.5));
        at(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), front.add(0.0, 1.2, 0.0), 90, 1.0);
        sound(player, SoundEvents.SAND_BREAK, 1.2F);
        return true;
    }

    private static boolean scrapBomb(ServerPlayer player, int power) {
        Vec3 center = lookTarget(player, 16.0);
        line(player, ParticleTypes.SMOKE, player.getEyePosition(), center);
        LastingEffects.start(player, "scrap_bomb", 14, 14, owner -> {
            for (LivingEntity target : enemiesAt(owner, center, 3.5)) {
                strike(owner, target, 10.0F + 2.0F * power);
                target.igniteForSeconds(3.0F);
                push(target, center, 0.8, 0.4);
            }
            at(owner, ParticleTypes.EXPLOSION_EMITTER, center, 1, 0.0);
            owner.level().playSound(null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.5F, 1.1F);
        });
        sound(player, SoundEvents.TNT_PRIMED, 1.2F);
        return true;
    }

    private static boolean royalDecree(ServerPlayer player, int power) {
        for (Player friend : friends(player, 14.0)) {
            effect(player, friend, MobEffects.STRENGTH, 240, 1);
            effect(player, friend, MobEffects.HASTE, 240, 1);
            effect(player, friend, MobEffects.LUCK, 240, 1);
        }
        int tribute = 0;
        for (LivingEntity target : enemies(player, 14.0)) {
            effect(player, target, MobEffects.WEAKNESS, 200, 1);
            effect(player, target, MobEffects.GLOWING, 200, 0);
            if (magic(player, target, 6.0F + power) && tribute++ < 4) {
                target.spawnAtLocation(player.level(), Items.GOLD_NUGGET.getDefaultInstance().copyWithCount(2 + player.getRandom().nextInt(4)));
            }
        }
        burst(player, ParticleTypes.WAX_ON, 5.0, 60);
        sound(player, SoundEvents.RAID_HORN, 0.9F);
        return true;
    }

    private static boolean pounce(ServerPlayer player, int power) {
        Vec3 look = player.getLookAngle();
        leap(player, new Vec3(look.x * 1.3, 0.5, look.z * 1.3));
        LastingEffects.start(player, "pounce", 20, 1, owner -> {
            List<LivingEntity> targets = enemies(owner, 1.6);
            if (!targets.isEmpty()) {
                LivingEntity target = targets.getFirst();
                strike(owner, target, 7.0F + 1.5F * power);
                effect(owner, target, MobEffects.SLOWNESS, 40, 2);
                at(owner, ParticleTypes.SWEEP_ATTACK, target.getBoundingBox().getCenter(), 3, 0.4);
                sound(owner, SoundEvents.PLAYER_ATTACK_CRIT, 0.8F);
                LastingEffects.stop(owner, "pounce");
            }
        });
        sound(player, SoundEvents.FOX_AGGRO, 0.8F);
        return true;
    }

    private static boolean feralHowl(ServerPlayer player, int power) {
        for (Player friend : friends(player, 16.0)) {
            effect(player, friend, MobEffects.SPEED, 160 + 20 * power, 1);
            effect(player, friend, MobEffects.HASTE, 160 + 20 * power, 0);
        }
        player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(32.0), entity -> entity != player && entity.isAlive())
            .forEach(entity -> effect(player, entity, MobEffects.GLOWING, 160, 0));
        ring(player, ParticleTypes.CRIT, player.position(), 4.0);
        sound(player, SoundEvents.WARDEN_ANGRY, 1.8F);
        return true;
    }

    private static boolean primalFury(ServerPlayer player, int power) {
        int ticks = 180 + 10 * power;
        effect(player, player, MobEffects.HASTE, ticks, 3);
        effect(player, player, MobEffects.STRENGTH, ticks, 1);
        effect(player, player, MobEffects.REGENERATION, ticks, 1);
        effect(player, player, MobEffects.JUMP_BOOST, ticks, 1);
        LastingEffects.start(player, "primal_fury", ticks, 5, owner -> burst(owner, new DustParticleOptions(0xFFA23A, 1.2F), 1.2, 4));
        sound(player, SoundEvents.RAVAGER_ROAR, 1.4F);
        return true;
    }
}
