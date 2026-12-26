package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import com.relicbound.rarity.GearCategory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ranger: a fan of arrows that needs no ammunition. */
public final class ArrowVolleyAbility extends Ability {
    private static final int ARROWS = 7;
    private static final float DEGREES_BETWEEN = 5.0F;

    public ArrowVolleyAbility() {
        super("arrow_volley", 15);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        ItemStack held = player.getMainHandItem();
        // The affixes and enchantments of a held bow count. Otherwise the arrows act as if shot from a plain one.
        ItemStack weapon = GearCategory.of(held) == GearCategory.RANGED ? held : new ItemStack(Items.BOW);
        for (int index = 0; index < ARROWS; index++) {
            Arrow arrow = new Arrow(player.level(), player, new ItemStack(Items.ARROW), weapon);
            float angle = (index - (ARROWS - 1) / 2.0F) * DEGREES_BETWEEN;
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + angle, 0.0F, 2.8F, 0.5F);
            arrow.setBaseDamage(1.8 + 0.25 * level);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            player.level().addFreshEntity(arrow);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }
}
