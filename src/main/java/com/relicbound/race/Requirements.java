package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import com.relicbound.quest.QuestLog;
import com.relicbound.quest.Quests;
import com.relicbound.village.SettlementManager;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What a player has to do for an evolution, or to unlock a race. Everything is read from the systems that already keep
 * track of it. Only trials are counted by the race system itself.
 *
 * @param level      character level
 * @param bosses     kills per boss
 * @param dungeons   wins per dungeon, on any difficulty
 * @param stories    finished story quests, by quest id
 * @param quests     finished quests of any kind
 * @param reputation points in the village that likes the player best
 * @param trial      how often the race's trial has to be done
 * @param items      taken from the player when they evolve
 */
public record Requirements(int level, Map<Holder<EntityType<?>>, Integer> bosses, Map<String, Integer> dungeons, List<Identifier> stories, int quests, int reputation,
                           int trial, List<Material> items) {
    public record Material(Holder<Item> item, int count) {
        static final Codec<Material> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Item.CODEC.fieldOf("item").forGetter(Material::item),
            Codec.intRange(1, 999).optionalFieldOf("count", 1).forGetter(Material::count)
        ).apply(instance, Material::new));
    }

    /** One line of a list of requirements, worked out by the server. */
    public record Status(Component text, int done, int needed) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Status> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, Status::text, ByteBufCodecs.VAR_INT, Status::done, ByteBufCodecs.VAR_INT, Status::needed, Status::new);

        public boolean isMet() {
            return this.done >= this.needed;
        }
    }

    public static final Requirements NONE = new Requirements(1, Map.of(), Map.of(), List.of(), 0, 0, 0, List.of());

    public static final Codec<Requirements> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, PlayerProgress.MAX_LEVEL).optionalFieldOf("level", 1).forGetter(Requirements::level),
        Codec.unboundedMap(BuiltInRegistries.ENTITY_TYPE.holderByNameCodec(), ExtraCodecs.POSITIVE_INT).optionalFieldOf("bosses", Map.of()).forGetter(Requirements::bosses),
        Codec.unboundedMap(Codec.STRING, ExtraCodecs.POSITIVE_INT).optionalFieldOf("dungeons", Map.of()).forGetter(Requirements::dungeons),
        Identifier.CODEC.listOf().optionalFieldOf("stories", List.of()).forGetter(Requirements::stories),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("quests", 0).forGetter(Requirements::quests),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("reputation", 0).forGetter(Requirements::reputation),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("trial", 0).forGetter(Requirements::trial),
        Material.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Requirements::items)
    ).apply(instance, Requirements::new));

    /** @param trialText what the trial is, or null if there is none */
    public List<Status> check(ServerPlayer player, int trialDone, @Nullable Component trialText) {
        List<Status> lines = new ArrayList<>();
        PlayerProgress progress = Progression.get(player);
        QuestLog log = Quests.get(player);
        if (this.level > 1) {
            lines.add(line("level", Math.min(progress.level(), this.level), this.level));
        }
        this.bosses.forEach((boss, count) -> lines.add(
            line("boss", Math.min(count, progress.bossKills(EntityType.getKey(boss.value()).toString())), count, boss.value().getDescription())));
        this.dungeons.forEach((dungeon, count) -> {
            int wins = progress.dungeons().entrySet().stream().filter(entry -> entry.getKey().startsWith(dungeon + "/")).mapToInt(Map.Entry::getValue).sum();
            lines.add(line("dungeon", Math.min(count, wins), count, Component.translatable("dungeon.relicbound." + dungeon)));
        });
        for (Identifier story : this.stories) {
            Component title = Component.translatable("quest." + story.getNamespace() + "." + story.getPath().replace('/', '.') + ".title");
            lines.add(line("story", log.stories().contains(story.toString()) ? 1 : 0, 1, title));
        }
        if (this.quests > 0) {
            lines.add(line("quests", Math.min(log.total(), this.quests), this.quests));
        }
        if (this.reputation > 0) {
            lines.add(line("reputation", Math.clamp(SettlementManager.bestReputation(player), 0, this.reputation), this.reputation));
        }
        if (this.trial > 0 && trialText != null) {
            lines.add(new Status(trialText, Math.min(trialDone, this.trial), this.trial));
        }
        for (Material material : this.items) {
            int carried = player.getInventory().clearOrCountMatchingItems(stack -> stack.is(material.item), 0, player.inventoryMenu.getCraftSlots());
            lines.add(line("item", Math.min(carried, material.count), material.count, material.item.value().getName()));
        }
        return lines;
    }

    private static Status line(String kind, int done, int needed, Object... arguments) {
        return new Status(Component.translatable("requirement.relicbound." + kind, arguments), done, needed);
    }

    /** Takes the materials. Only call this after everything has been checked. */
    void pay(ServerPlayer player) {
        for (Material material : this.items) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(material.item), material.count, player.inventoryMenu.getCraftSlots());
        }
        player.getInventory().setChanged();
        player.inventoryMenu.sendAllDataToRemote();
    }
}
