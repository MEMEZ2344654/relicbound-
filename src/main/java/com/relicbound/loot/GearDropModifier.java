package com.relicbound.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.config.ServerConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

/**
 * Adds a piece of random gear to loot. Data packs can add more of these or change ours.
 *
 * <p>{@code tables} lists loot tables by full name, or by the start of their path when it ends with a slash, such as
 * {@code chests/}. {@code pools} are item tags with weights. {@code min_rank} is the lowest rarity rank, from 0 to 5.
 */
public final class GearDropModifier extends LootModifier {
    public record Pool(TagKey<Item> items, int weight) {
        private static final Codec<Pool> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TagKey.codec(Registries.ITEM).fieldOf("items").forGetter(Pool::items),
            ExtraCodecs.POSITIVE_INT.fieldOf("weight").forGetter(Pool::weight)
        ).apply(instance, Pool::new));
    }

    public static final MapCodec<GearDropModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).and(instance.group(
        Codec.STRING.listOf().fieldOf("tables").forGetter(modifier -> modifier.tables),
        Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(modifier -> modifier.chance),
        Pool.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("pools").forGetter(modifier -> modifier.pools),
        Codec.intRange(0, 5).optionalFieldOf("min_rank", 0).forGetter(modifier -> modifier.minRank)
    )).apply(instance, GearDropModifier::new));

    private final List<String> tables;
    private final float chance;
    private final List<Pool> pools;
    private final int minRank;

    public GearDropModifier(LootItemCondition[] conditions, List<String> tables, float chance, List<Pool> pools, int minRank) {
        super(conditions);
        this.tables = tables;
        this.chance = chance;
        this.pools = pools;
        this.minRank = minRank;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> loot, LootContext context) {
        if (matches(this.tables, context.getQueriedLootTableId()) && isEarned(context)
            && context.getRandom().nextFloat() < this.chance * ServerConfig.GEAR_DROP_CHANCE.get()) {
            ItemStack stack = this.pickItem(context);
            if (!stack.isEmpty()) {
                GearRoller.roll(stack, GearRoller.Source.LOOT, LootLuck.of(context), this.minRank, context.getRandom());
                loot.add(stack);
            }
        }
        return loot;
    }

    static boolean matches(List<String> tables, Identifier id) {
        return tables.stream().anyMatch(name -> name.endsWith("/") ? id.getPath().startsWith(name) : id.toString().equals(name));
    }

    /** Mobs only drop extras when they are hostile and a player killed them, so farms do not flood the world with it. */
    static boolean isEarned(LootContext context) {
        return !context.hasParameter(LootContextParams.DAMAGE_SOURCE)
            || context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof Enemy
            && context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER);
    }

    private ItemStack pickItem(LootContext context) {
        int roll = context.getRandom().nextInt(this.pools.stream().mapToInt(Pool::weight).sum());
        for (Pool pool : this.pools) {
            roll -= pool.weight;
            if (roll < 0) {
                return BuiltInRegistries.ITEM.get(pool.items)
                    .flatMap(items -> ((HolderSet<Item>) items).getRandomElement(context.getRandom()))
                    .map(ItemStack::new).orElse(ItemStack.EMPTY);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
