package com.relicbound.skill;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum SkillTree {
    WARRIOR(0xE0574A),
    RANGER(0x63C15A),
    ARCANIST(0x9A7BFF),
    DELVER(0xE0B04A);

    private final int color;

    SkillTree(int color) {
        this.color = color;
    }

    public int color() {
        return this.color;
    }

    public Component displayName() {
        return Component.translatable("skill_tree.relicbound." + this.name().toLowerCase(Locale.ROOT));
    }
}
