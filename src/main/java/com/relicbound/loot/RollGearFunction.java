package com.relicbound.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

/** Loot function {@code relicbound:roll_gear}. Gives an item a random rarity of at least {@code min_rank}, from 0 to 5. */
public final class RollGearFunction extends LootItemConditionalFunction {
    public static final MapCodec<RollGearFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).and(
        Codec.intRange(0, 5).optionalFieldOf("min_rank", 0).forGetter(function -> function.minRank)
    ).apply(instance, RollGearFunction::new));

    private final int minRank;

    private RollGearFunction(List<LootItemCondition> conditions, int minRank) {
        super(conditions);
        this.minRank = minRank;
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        GearRoller.roll(stack, GearRoller.Source.LOOT, LootLuck.of(context), this.minRank, context.getRandom());
        return stack;
    }

    @Override
    public LootItemFunctionType<RollGearFunction> getType() {
        return ModLootFunctions.ROLL_GEAR.get();
    }
}
