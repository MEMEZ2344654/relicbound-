package com.relicbound.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.config.ServerConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

/** Adds one random item of a tag to loot: an artifact, or cursed shards. {@code tables} works like in {@link GearDropModifier}. */
public final class ArtifactDropModifier extends LootModifier {
    public static final MapCodec<ArtifactDropModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).and(instance.group(
        Codec.STRING.listOf().fieldOf("tables").forGetter(modifier -> modifier.tables),
        Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(modifier -> modifier.chance),
        TagKey.codec(Registries.ITEM).fieldOf("items").forGetter(modifier -> modifier.items),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_count", 1).forGetter(modifier -> modifier.maxCount)
    )).apply(instance, ArtifactDropModifier::new));

    private final List<String> tables;
    private final float chance;
    private final TagKey<Item> items;
    private final int maxCount;

    public ArtifactDropModifier(LootItemCondition[] conditions, List<String> tables, float chance, TagKey<Item> items, int maxCount) {
        super(conditions);
        this.tables = tables;
        this.chance = chance;
        this.items = items;
        this.maxCount = maxCount;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> loot, LootContext context) {
        if (GearDropModifier.matches(this.tables, context.getQueriedLootTableId()) && GearDropModifier.isEarned(context)
            && context.getRandom().nextFloat() < this.chance * ServerConfig.ARTIFACT_DROP_CHANCE.get()) {
            BuiltInRegistries.ITEM.get(this.items).flatMap(items -> items.getRandomElement(context.getRandom()))
                .ifPresent(item -> loot.add(new ItemStack(item, 1 + context.getRandom().nextInt(this.maxCount))));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
