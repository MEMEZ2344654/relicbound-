package com.relicbound.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * What finishing a quest gives.
 *
 * @param xp         progression XP
 * @param reputation with the village of the quest giver
 * @param prosperity for that village
 * @param gear       lowest rarity rank of a random piece of gear, or -1 for none
 */
public record QuestRewards(int xp, int emeralds, int reputation, int prosperity, int gear, List<Reward> items) {
    public record Reward(Item item, int count) {
        static final Codec<Reward> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Reward::item),
            Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Reward::count)
        ).apply(instance, Reward::new));

        public ItemStack stack() {
            return new ItemStack(this.item, this.count);
        }
    }

    public static final Codec<QuestRewards> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(0, 100000).optionalFieldOf("xp", 0).forGetter(QuestRewards::xp),
        Codec.intRange(0, 640).optionalFieldOf("emeralds", 0).forGetter(QuestRewards::emeralds),
        Codec.intRange(0, 500).optionalFieldOf("reputation", 0).forGetter(QuestRewards::reputation),
        Codec.intRange(0, 1000).optionalFieldOf("prosperity", 0).forGetter(QuestRewards::prosperity),
        Codec.intRange(-1, 6).optionalFieldOf("gear", -1).forGetter(QuestRewards::gear),
        Reward.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(QuestRewards::items)
    ).apply(instance, QuestRewards::new));
}
