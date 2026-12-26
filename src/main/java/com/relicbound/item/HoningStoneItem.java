package com.relicbound.item;

import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Makes the affixes of a piece of gear better, but never worse. Rarity and affixes stay the same. */
public final class HoningStoneItem extends HintItem {
    public HoningStoneItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stone, Slot slot, ClickAction action, Player player) {
        RolledGear gear = Gear.get(slot.getItem());
        if (action != ClickAction.SECONDARY || gear == null || !slot.allowModification(player)) {
            return false;
        }
        boolean clientSide = player.level().isClientSide();
        // The creative inventory only runs on the client. Everywhere else the server rolls and sends the result.
        if (!clientSide || player.isCreative()) {
            RandomSource random = RandomSource.create();
            List<AffixRoll> honed = gear.affixes().stream().map(roll -> hone(roll, gear.rarity().power(), random)).toList();
            ItemStack better = slot.getItem().copy();
            Gear.set(better, gear.rarity(), honed);
            Gear.updateDormant(better, player);
            slot.set(better);
            stone.consume(1, player);
        }
        if (clientSide) {
            player.playSound(SoundEvents.GRINDSTONE_USE, 0.8F, 1.3F);
        }
        return true;
    }

    private static AffixRoll hone(AffixRoll roll, float power, RandomSource random) {
        Affix affix = roll.affix();
        if (affix == null || !affix.hasValue() || affix.type() == Affix.Type.CURSE) {
            return roll;
        }
        float value = Math.round(affix.valueAt(0.5F + random.nextFloat() * 0.5F, power) * 1000.0F) / 1000.0F;
        return value > roll.value() ? new AffixRoll(roll.name(), value) : roll;
    }
}
