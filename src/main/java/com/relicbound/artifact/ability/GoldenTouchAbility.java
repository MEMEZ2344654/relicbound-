package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import com.relicbound.progression.ProgressionEvents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Miser's Hand: turns a weakened enemy into gold. Bosses and healthy enemies only lose some health. */
public final class GoldenTouchAbility extends Ability {
    private static final double RANGE = 9.0;
    private static final float LETHAL = 10000.0F;

    public GoldenTouchAbility() {
        super("golden_touch", 28);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 eyes = player.getEyePosition();
        Vec3 end = eyes.add(player.getLookAngle().scale(RANGE));
        LivingEntity target = targetsAround(player, new AABB(eyes, end).inflate(1.0)).stream()
            .filter(found -> found.getBoundingBox().inflate(0.4).clip(eyes, end).isPresent() && player.hasLineOfSight(found))
            .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (target == null) {
            return false;
        }
        boolean turns = target instanceof Enemy && !target.getType().is(ProgressionEvents.BOSSES) && target.getHealth() / target.getMaxHealth() < 0.35F + 0.05F * level;
        if (turns) {
            // As a normal kill, so it still drops loot and gives XP.
            target.invulnerableTime = 0;
            target.hurtServer(player.level(), player.damageSources().playerAttack(player), LETHAL);
            Block.popResource(player.level(), target.blockPosition(), new ItemStack(Items.GOLD_INGOT, 1 + (level + player.getRandom().nextInt(2)) / 2));
        } else {
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 8.0F + 3.0F * level);
        }
        player.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), target.getX(), target.getY(0.5), target.getZ(),
            40, 0.3, 0.5, 0.3, 0.1);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_GOLD.value(), SoundSource.PLAYERS, 1.2F, 0.7F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2F, 1.3F);
        return true;
    }
}
