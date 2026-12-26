package com.relicbound.race;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

/** A player's race in its current evolution. Known on both sides. */
public record ActiveRace(Identifier id, Race race, int stage) {
    public RaceForm form() {
        return this.race.form(this.stage);
    }

    public MutableComponent formName() {
        return this.race.formName(this.id, this.stage);
    }

    public boolean isFinal() {
        return this.stage >= this.race.lastStage();
    }
}
