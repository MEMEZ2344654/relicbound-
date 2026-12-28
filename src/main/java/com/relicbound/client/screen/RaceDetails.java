package com.relicbound.client.screen;

import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.client.ModKeys;
import com.relicbound.config.ServerConfig;
import com.relicbound.progression.PlayerStat;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import com.relicbound.race.Race;
import com.relicbound.race.RaceElement;
import com.relicbound.race.RaceNode;
import com.relicbound.race.RacePowers;
import com.relicbound.race.RaceTrait;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** A scrolling text about a race. Used while choosing one, and later in the character screen. */
final class RaceDetails {
    private static final int LINE = 10;
    private static final int ICON = 19;

    private interface Row {
        void render(GuiGraphics graphics, int x, int y);
    }

    private record Placed(int y, int height, Row row) {
    }

    private final Font font;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final List<Placed> rows = new ArrayList<>();
    private int contentHeight;
    private int scroll;

    RaceDetails(Font font, int x, int y, int width, int height) {
        this.font = font;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Fills in everything about a race.
     *
     * @param level   the player's character level
     * @param choosing whether this is for someone who is still choosing. Shows everything as it will be, and the evolutions
     */
    void show(ActiveRace shown, int level, boolean choosing) {
        this.rows.clear();
        this.contentHeight = 0;
        Race race = shown.race();
        this.text(shown.text("description"), PanelStyle.TEXT, 0);
        this.gap(3);

        if (shown.needsElement()) {
            this.title(race.elementKind() + "s");
            for (RaceElement element : race.elements()) {
                this.text(element.displayName(), ARGB.opaque(element.color()), 4);
            }
            this.text(Component.translatable("gui.relicbound.race." + race.elementKind() + ".next"), PanelStyle.TEXT_DIM, 4);
            this.gap(3);
        } else if (shown.element() != null) {
            this.title(race.elementKind());
            this.text(shown.element().displayName(), ARGB.opaque(shown.element().color()), 4);
            this.gap(3);
        }
        this.title("stats");
        boolean any = false;
        for (PlayerStat stat : PlayerStat.values()) {
            int points = shown.form().stat(stat);
            if (points != 0) {
                double value = points * (points < 0 ? ServerConfig.RACE_WEAKNESSES : ServerConfig.RACE_BONUSES).get();
                String number = (value > 0 ? "+" : "") + (value == Math.rint(value) ? Integer.toString((int) value) : String.format("%.1f", value));
                this.text(Component.translatable("gui.relicbound.race.stat", number, stat.displayName()), points > 0 ? PanelStyle.GOOD : PanelStyle.BAD, 4);
                any = true;
            }
        }
        if (!any) {
            this.text(Component.translatable("gui.relicbound.race.no_stats"), PanelStyle.TEXT_DIM, 4);
        }

        this.flight(shown);
        if (race.stamina() > 0) {
            this.gap(3);
            this.title("stamina");
            this.text(Component.translatable(race.elementKind().equals("animal") ? "gui.relicbound.race.stamina.animal" : "gui.relicbound.race.stamina"), PanelStyle.TEXT, 4);
        }
        if (choosing) {
            this.gap(3);
            this.title("strengths");
            this.text(shown.text("strengths"), PanelStyle.GOOD, 4);
            this.gap(3);
            this.title("weaknesses");
            this.text(shown.text("weaknesses"), PanelStyle.BAD, 4);
        }

        this.gap(3);
        RacePowers powers = choosing ? RacePowers.NONE : ClientRaces.powers();
        if (!race.abilities().isEmpty()) {
            this.title("abilities");
        }
        for (Race.AbilityUnlock unlock : powers.abilities(race)) {
            this.ability(shown, unlock, powers, level, choosing);
        }
        if (choosing && !race.tree().isEmpty()) {
            this.gap(1);
            this.title("powers");
            race.tree().stream().filter(node -> node.ability().isPresent()).forEach(node -> this.text(
                Component.translatable("gui.relicbound.race.power_at", node.ability().get().ability().displayName(), node.level()), PanelStyle.HIGHLIGHT, 4));
        }
        if (race.gift().isPresent() && ServerConfig.DEATH_GIFTS.get()) {
            this.gap(1);
            this.title("death_gift");
            this.text(race.gift().get().displayName(), PanelStyle.HIGHLIGHT, 4);
            this.text(race.gift().get().description(), PanelStyle.TEXT, 4);
        }
        this.gap(1);
        this.title("passives");
        race.traits().stream().filter(trait -> !trait.weakness()).forEach(trait -> this.trait(shown, trait, level));
        powers.known(race).flatMap(node -> node.trait().stream()).forEach(trait -> this.trait(shown, trait, level));
        this.gap(3);
        if (race.traits().stream().anyMatch(RaceTrait::weakness)) {
            this.title("weak_points");
        }
        race.traits().stream().filter(RaceTrait::weakness).forEach(trait -> this.trait(shown, trait, level));

        this.affinity(shown);
        this.gap(3);
        this.title("trial");
        this.text(race.trial().description(), PanelStyle.TEXT, 4);
        if (choosing) {
            this.gap(3);
            this.title("evolutions");
            for (int stage = 0; stage < race.forms().size(); stage++) {
                int needed = race.form(stage).requirements().level();
                Component name = race.formName(shown.id(), stage);
                this.text(stage == 0 ? name : Component.translatable("gui.relicbound.race.evolution_at", name, needed), stage == shown.stage() ? PanelStyle.HIGHLIGHT : PanelStyle.TEXT, 4);
            }
        }
        this.scroll = Mth.clamp(this.scroll, 0, this.maxScroll());
    }

    /** Wings, or when they grow. */
    private void flight(ActiveRace shown) {
        if (!ServerConfig.RACE_FLIGHT.get()) {
            return;
        }
        for (int stage = shown.stage(); stage < shown.race().forms().size(); stage++) {
            float seconds = shown.race().form(stage).flight();
            if (seconds > 0.0F) {
                Component text = stage > shown.stage() ? Component.translatable("gui.relicbound.race.flight.later", shown.race().formName(shown.id(), stage))
                    : !ServerConfig.RACE_TIRING_WINGS.get() ? Component.translatable("gui.relicbound.race.flight.unlimited")
                    : Component.translatable("gui.relicbound.race.flight", Math.round(seconds * ServerConfig.RACE_FLIGHT_TIME.get()));
                this.gap(3);
                this.title("wings");
                this.text(text, stage > shown.stage() ? PanelStyle.TEXT_DIM : PanelStyle.GOOD, 4);
                return;
            }
        }
    }

    private void affinity(ActiveRace shown) {
        Race.Affinity affinity = shown.race().affinity();
        if (affinity.armor().isEmpty() && affinity.artifact().isEmpty() && affinity.realm().isEmpty()) {
            return;
        }
        this.gap(3);
        this.title("affinity");
        affinity.armor().ifPresent(armor -> this.text(Component.translatable("gui.relicbound.race.affinity.armor", Component.translatable("armor_set.relicbound." + armor)), PanelStyle.TEXT, 4));
        affinity.artifact().ifPresent(artifact -> this.text(Component.translatable("gui.relicbound.race.affinity.artifact", Component.translatable("item.relicbound." + artifact)), PanelStyle.TEXT, 4));
        affinity.realm().ifPresent(realm -> this.text(Component.translatable("gui.relicbound.race.affinity.realm", realm.displayName()), PanelStyle.TEXT, 4));
        int prices = Math.round(shown.race().prices() * 100.0F);
        if (prices != 0) {
            this.text(Component.translatable(prices > 0 ? "gui.relicbound.race.prices.higher" : "gui.relicbound.race.prices.lower", Math.abs(prices)), prices > 0 ? PanelStyle.BAD : PanelStyle.GOOD, 4);
        }
    }

    private void ability(ActiveRace shown, Race.AbilityUnlock unlock, RacePowers powers, int level, boolean choosing) {
        boolean unlocked = unlock.isUnlocked(shown.stage(), level);
        int slot = powers.keyOf(shown.race(), unlock.ability());
        Component name = slot < 0 ? Component.translatable("gui.relicbound.race.no_key", unlock.ability().displayName())
            : Component.translatable("gui.relicbound.race.ability", unlock.ability().displayName(), ModKeys.raceKey(slot).getTranslatedKeyMessage());
        RaceNode.Upgrade upgrade = powers.upgrade(shown.race(), unlock.ability());
        this.add(ICON, (graphics, left, top) -> {
            PanelStyle.slot(graphics, left + 4, top);
            graphics.blit(RenderPipelines.GUI_TEXTURED, AbilityOverlay.icon(unlock.ability()), left + 4, top, 0, 0, 16, 16, 16, 16);
            if (!unlocked) {
                graphics.fill(left + 4, top, left + 20, top + 16, PanelStyle.VEIL);
            }
            graphics.drawString(this.font, name, left + 24, top, unlocked ? PanelStyle.HIGHLIGHT : PanelStyle.TEXT_DIM, false);
            Component state = unlocked ? this.cooldown(unlock, upgrade, choosing) : lock(shown, unlock.stage(), unlock.level());
            graphics.drawString(this.font, state, left + 24, top + 9, unlocked ? PanelStyle.TEXT_DIM : PanelStyle.BAD, false);
        });
        this.text(unlock.ability().description(), unlocked ? PanelStyle.TEXT : PanelStyle.TEXT_DIM, 4);
        this.gap(2);
    }

    private Component cooldown(Race.AbilityUnlock unlock, RaceNode.Upgrade upgrade, boolean choosing) {
        var player = Minecraft.getInstance().player;
        float remaining = player == null || choosing ? 0.0F : AbilityCooldowns.remaining(player, unlock.ability(), 0.0F);
        int total = player == null ? unlock.ability().cooldownTicks() : AbilityCooldowns.totalTicks(player, unlock.ability());
        return remaining > 0.0F ? Component.translatable("gui.relicbound.race.ready_in", Mth.ceil(remaining * total / 20.0F))
            : unlock.ability().isHeld() ? Component.translatable("gui.relicbound.race.cost_held", Math.round(unlock.ability().drainPerSecond() * (1.0F - upgrade.stamina())))
            : unlock.stamina() > 0 ? Component.translatable("gui.relicbound.race.cost", unlock.cost(upgrade), Math.round(total / 20.0F))
            : Component.translatable("gui.relicbound.race.cooldown", Math.round(total / 20.0F));
    }

    private void trait(ActiveRace shown, RaceTrait trait, int level) {
        boolean unlocked = trait.isUnlocked(shown.stage(), level);
        this.text(trait.displayName(), !unlocked ? PanelStyle.TEXT_DIM : trait.weakness() ? PanelStyle.BAD : PanelStyle.GOLD, 4);
        if (!unlocked) {
            this.text(lock(shown, trait.stage(), trait.level()), PanelStyle.BAD, 10);
        }
        this.text(trait.description(), unlocked ? PanelStyle.TEXT : PanelStyle.TEXT_DIM, 10);
    }

    /** What is missing for something that is still locked. */
    private static Component lock(ActiveRace shown, int stage, int level) {
        return shown.stage() < stage ? Component.translatable("gui.relicbound.race.needs_form", shown.race().formName(shown.id(), stage))
            : Component.translatable("gui.relicbound.race.needs_level", level);
    }

    // --- Rows ------------------------------------------------------------------------------------------------------

    private void add(int rowHeight, Row row) {
        this.rows.add(new Placed(this.contentHeight, rowHeight, row));
        this.contentHeight += rowHeight;
    }

    private void gap(int pixels) {
        this.contentHeight += pixels;
    }

    private void title(String name) {
        Component text = Component.translatable("gui.relicbound.race.title." + name);
        this.add(12, (graphics, left, top) -> {
            PanelStyle.title(graphics, this.font, text, left, top + 1);
            graphics.fillGradient(left + this.font.width(text) + 5, top + 5, left + this.width - 12, top + 6, 0xFF8A6430, 0xFF8A6430);
        });
    }

    void text(Component text, int color, int indent) {
        for (FormattedCharSequence line : this.font.split(text, this.width - 10 - indent)) {
            this.add(LINE, (graphics, left, top) -> graphics.drawString(this.font, line, left + indent, top, color, false));
        }
    }

    private int maxScroll() {
        return Math.max(0, this.contentHeight - this.height + 8);
    }

    boolean contains(double mouseX, double mouseY) {
        return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
    }

    void scrollBy(double amount) {
        this.scroll = Mth.clamp(this.scroll - (int) Math.round(amount * 14.0), 0, this.maxScroll());
    }

    void toTop() {
        this.scroll = 0;
    }

    void render(GuiGraphics graphics, @Nullable Integer accent) {
        PanelStyle.inset(graphics, this.x, this.y, this.width, this.height);
        graphics.enableScissor(this.x + 2, this.y + 2, this.x + this.width - 2, this.y + this.height - 2);
        int top = this.y + 4 - this.scroll;
        for (Placed placed : this.rows) {
            if (top + placed.y + placed.height > this.y && top + placed.y < this.y + this.height) {
                placed.row.render(graphics, this.x + 4, top + placed.y);
            }
        }
        graphics.disableScissor();
        if (this.maxScroll() > 0) {
            int track = this.height - 4;
            int bar = Math.max(10, track * this.height / (this.contentHeight + 8));
            int barTop = this.y + 2 + (track - bar) * this.scroll / this.maxScroll();
            PanelStyle.scrollbar(graphics, this.x + this.width - 5, this.y + 2, track, barTop, bar, accent == null ? 0x9A8AB8 : accent);
        }
    }
}
