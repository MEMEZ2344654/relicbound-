package com.relicbound.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Everything about one player's quests. It never changes; each step returns a new one.
 *
 * @param active  quests the player works on
 * @param stories story quests they finished
 * @param total   number of finished quests of every kind
 * @param day     the day {@code today} belongs to
 * @param today   offers taken and people talked to today. Both only work once a day
 * @param tracked the quest shown on the screen, or empty
 * @param village the last village visited, for the Homeward Bell
 */
public record QuestLog(List<Quest> active, Set<String> stories, int total, long day, Set<String> today, String tracked, Optional<GlobalPos> village) {
    public static final QuestLog EMPTY = new QuestLog(List.of(), Set.of(), 0, 0L, Set.of(), "", Optional.empty());

    private static final Codec<Set<String>> STRINGS = Codec.STRING.listOf().xmap(Set::copyOf, List::copyOf);

    public static final Codec<QuestLog> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Quest.CODEC.listOf().optionalFieldOf("active", List.of()).forGetter(QuestLog::active),
        STRINGS.optionalFieldOf("stories", Set.of()).forGetter(QuestLog::stories),
        Codec.INT.optionalFieldOf("total", 0).forGetter(QuestLog::total),
        Codec.LONG.optionalFieldOf("day", 0L).forGetter(QuestLog::day),
        STRINGS.optionalFieldOf("today", Set.of()).forGetter(QuestLog::today),
        Codec.STRING.optionalFieldOf("tracked", "").forGetter(QuestLog::tracked),
        GlobalPos.CODEC.optionalFieldOf("village").forGetter(QuestLog::village)
    ).apply(instance, QuestLog::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, QuestLog> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public @Nullable Quest find(String id) {
        return this.active.stream().filter(quest -> quest.id().equals(id)).findFirst().orElse(null);
    }

    public @Nullable Quest trackedQuest() {
        return this.find(this.tracked);
    }

    boolean didToday(String what, long now) {
        return this.day == now && this.today.contains(what);
    }

    QuestLog withDoneToday(String what, long now) {
        Set<String> done = this.day == now ? new HashSet<>(this.today) : new HashSet<>();
        done.add(what);
        return new QuestLog(this.active, this.stories, this.total, now, Set.copyOf(done), this.tracked, this.village);
    }

    QuestLog withQuest(Quest quest) {
        List<Quest> quests = new ArrayList<>(this.active);
        quests.add(quest);
        return new QuestLog(List.copyOf(quests), this.stories, this.total, this.day, this.today, quest.id(), this.village);
    }

    QuestLog withoutQuest(Quest quest) {
        List<Quest> quests = this.active.stream().filter(other -> !other.id().equals(quest.id())).toList();
        String next = !this.tracked.equals(quest.id()) ? this.tracked : quests.isEmpty() ? "" : quests.getLast().id();
        return new QuestLog(quests, this.stories, this.total, this.day, this.today, next, this.village);
    }

    QuestLog withFinished(Quest quest) {
        QuestLog rest = this.withoutQuest(quest);
        Set<String> told = new HashSet<>(this.stories);
        if (quest.story()) {
            told.add(quest.template().toString());
        }
        return new QuestLog(rest.active, Set.copyOf(told), this.total + 1, this.day, this.today, rest.tracked, this.village);
    }

    QuestLog withActive(UnaryOperator<Quest> change) {
        return new QuestLog(this.active.stream().map(change).toList(), this.stories, this.total, this.day, this.today, this.tracked, this.village);
    }

    QuestLog withTracked(String id) {
        return new QuestLog(this.active, this.stories, this.total, this.day, this.today, id, this.village);
    }

    QuestLog withVillage(GlobalPos pos) {
        return new QuestLog(this.active, this.stories, this.total, this.day, this.today, this.tracked, Optional.of(pos));
    }
}
