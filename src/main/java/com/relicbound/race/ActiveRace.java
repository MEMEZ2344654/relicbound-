package com.relicbound.race;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * A player's race in its current evolution. Known on both sides.
 *
 * @param race    already includes what the element adds
 * @param element null if the race has none, or if the player has not chosen yet
 */
public record ActiveRace(Identifier id, Race race, int stage, @Nullable RaceElement element) {
    /** @param element name of the variant, or empty */
    static ActiveRace of(Identifier id, Race race, int stage, String element) {
        RaceElement chosen = race.element(element);
        return new ActiveRace(id, chosen == null ? race : race.with(chosen), Math.min(stage, race.lastStage()), chosen);
    }

    public ActiveRace withStage(int newStage) {
        return new ActiveRace(this.id, this.race, newStage, this.element);
    }

    /** Whether the player still has to choose a variant of their race. */
    public boolean needsElement() {
        return this.element == null && !this.race.elements().isEmpty();
    }

    public RaceForm form() {
        return this.race.form(this.stage);
    }

    public MutableComponent formName() {
        return this.race.formName(this.id, this.stage);
    }

    /** Such as "Orc", or "Fire Dragonborn". */
    public MutableComponent name() {
        return this.element == null ? Race.name(this.id) : Race.text(this.id, "element." + this.element.name());
    }

    /** @param part {@code description}, {@code strengths} or {@code weaknesses} */
    public MutableComponent text(String part) {
        return Race.text(this.id, this.element == null ? part : "element." + this.element.name() + "." + part);
    }

    public boolean isFinal() {
        return this.stage >= this.race.lastStage();
    }
}
