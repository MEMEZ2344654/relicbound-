package com.relicbound.quest;

/** What this client knows about its own player's quests. Holds no client-only classes, so packets can use it. */
public final class ClientQuests {
    private static QuestLog log = QuestLog.EMPTY;

    private ClientQuests() {
    }

    public static QuestLog get() {
        return log;
    }

    public static void receive(QuestLog newLog) {
        log = newLog;
    }

    public static void clear() {
        log = QuestLog.EMPTY;
    }
}
