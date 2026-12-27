package com.relicbound.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.rarity.Gear;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/** Gives a rarity to all gear that comes out of a loot table, including tables of other mods. */
public final class RollRarityModifier extends LootModifier {
    public static final MapCodec<RollRarityModifier> CODEC =
        RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, RollRarityModifier::new));

    public RollRarityModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> loot, LootContext context) {
        // Block tables return items that players put there, so they are left alone.
        if (!context.getQueriedLootTableId().getPath().startsWith("blocks/")) {
            for (ItemStack stack : loot) {
                if (GearRoller.canRoll(stack) && Gear.get(stack) == null) {
                    GearRoller.roll(stack, GearRoller.Source.LOOT, LootLuck.of(context), 0, context.getRandom());
                }
            }
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
