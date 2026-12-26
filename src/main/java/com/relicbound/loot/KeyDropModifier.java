package com.relicbound.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.config.ServerConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

/** Adds a dungeon key to loot. {@code tables} works like in {@link GearDropModifier}. */
public final class KeyDropModifier extends LootModifier {
    public static final MapCodec<KeyDropModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).and(instance.group(
        Codec.STRING.listOf().fieldOf("tables").forGetter(modifier -> modifier.tables),
        Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(modifier -> modifier.chance),
        Item.CODEC.fieldOf("item").forGetter(modifier -> modifier.item)
    )).apply(instance, KeyDropModifier::new));

    private final List<String> tables;
    private final float chance;
    private final Holder<Item> item;

    public KeyDropModifier(LootItemCondition[] conditions, List<String> tables, float chance, Holder<Item> item) {
        super(conditions);
        this.tables = tables;
        this.chance = chance;
        this.item = item;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> loot, LootContext context) {
        if (GearDropModifier.matches(this.tables, context.getQueriedLootTableId()) && GearDropModifier.isEarned(context)
            && context.getRandom().nextFloat() < this.chance * ServerConfig.KEY_DROP_CHANCE.get()) {
            loot.add(new ItemStack(this.item));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
