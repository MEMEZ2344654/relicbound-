package com.relicbound.quest;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;
import java.util.TreeMap;

/** Loads all quests from data packs. Files with mistakes are named in the log and left out. */
public final class QuestTemplates extends SimpleJsonResourceReloadListener<QuestTemplate> {
    private static volatile Map<Identifier, QuestTemplate> templates = Map.of();

    QuestTemplates() {
        super(QuestTemplate.CODEC, FileToIdConverter.json("quest"));
    }

    /** In a fixed order, so that the same day always gives the same offers. */
    public static Map<Identifier, QuestTemplate> all() {
        return templates;
    }

    @Override
    protected void apply(Map<Identifier, QuestTemplate> loaded, ResourceManager resources, ProfilerFiller profiler) {
        templates = new TreeMap<>(loaded);
    }
}
