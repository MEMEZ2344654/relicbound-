package com.relicbound.client.screen;

import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.client.ModKeys;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.RaceTreePacket;
import com.relicbound.progression.ClientProgress;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import com.relicbound.race.Race;
import com.relicbound.race.RaceNode;
import com.relicbound.race.RacePowers;
import com.relicbound.race.ability.RacialAbility;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The power tree of a race: at the top what everyone of that race has, below it what they can learn, and under it the keys
 * that abilities can be put on.
 */
final class RaceTree {
    private static final int VIEW_Y = 32;
    private static final int VIEW_HEIGHT = 122;
    private static final int WIDTH = 164;
    private static final int[] COLUMNS = {48, 90, 132};
    private static final int FIRST_ROW = 20;
    private static final int ROW_HEIGHT = 37;
    /** Half the size of a node. */
    private static final int HALF = 11;
    private static final int KEYS_Y = 171;
    private static final int KEY_SIZE = 20;
    private static final int KEY_SPACING = 32;

    private final Font font;
    private final int left;
    private final int top;
    private int scroll;
    /** The ability that the next click on a key puts there. */
    private @Nullable RacialAbility picked;

    RaceTree(Font font, int left, int top) {
        this.font = font;
        this.left = left;
        this.top = top;
    }

    static int freePoints(ActiveRace race) {
        // An administrator can give more than the level pays for.
        return Math.max(0, ClientRaces.powers().free(race.race(), ClientProgress.get().level()));
    }

    // --- Places ----------------------------------------------------------------------------------------------------

    /** The middle of a node. The abilities a race starts with are in row -1. */
    private int nodeX(int column) {
        return this.left + COLUMNS[column];
    }

    private int nodeY(int row) {
        return this.top + VIEW_Y + FIRST_ROW + (row + 1) * ROW_HEIGHT - this.scroll;
    }

    private int keyX(int slot) {
        return this.left + 8 + slot * KEY_SPACING;
    }

    private static int maxScroll(Race race) {
        int rows = race.tree().stream().mapToInt(RaceNode::row).max().orElse(-1) + 2;
        return Math.max(0, 2 * FIRST_ROW + (rows - 1) * ROW_HEIGHT - VIEW_HEIGHT);
    }

    private boolean isInView(double mouseX, double mouseY) {
        return mouseX >= this.left && mouseX < this.left + WIDTH && mouseY >= this.top + VIEW_Y + 2 && mouseY < this.top + VIEW_Y + VIEW_HEIGHT - 2;
    }

    private boolean isAt(int column, int row, double mouseX, double mouseY) {
        return this.isInView(mouseX, mouseY) && Math.abs(mouseX - this.nodeX(column)) <= HALF && Math.abs(mouseY - this.nodeY(row)) <= HALF;
    }

    private int keyAt(double mouseX, double mouseY) {
        for (int slot = 0; slot < RacePowers.SLOTS; slot++) {
            if (mouseX >= this.keyX(slot) && mouseX < this.keyX(slot) + KEY_SIZE && mouseY >= this.top + KEYS_Y - 11 && mouseY < this.top + KEYS_Y + KEY_SIZE) {
                return slot;
            }
        }
        return -1;
    }

    private static @Nullable RaceNode nodeAt(RaceTree tree, Race race, double mouseX, double mouseY) {
        return race.tree().stream().filter(node -> tree.isAt(node.column(), node.row(), mouseX, mouseY)).findFirst().orElse(null);
    }

    private Race.@Nullable AbilityUnlock ownAt(Race race, double mouseX, double mouseY) {
        for (int index = 0; index < Math.min(COLUMNS.length, race.abilities().size()); index++) {
            if (this.isAt(index, -1, mouseX, mouseY)) {
                return race.abilities().get(index);
            }
        }
        return null;
    }

    /** The ability at a place that can be put on a key. */
    private @Nullable RacialAbility usableAt(ActiveRace race, double mouseX, double mouseY) {
        Race.AbilityUnlock own = this.ownAt(race.race(), mouseX, mouseY);
        if (own != null) {
            return own.ability();
        }
        RaceNode node = nodeAt(this, race.race(), mouseX, mouseY);
        return node != null && ClientRaces.powers().knows(node) ? node.ability().map(Race.AbilityUnlock::ability).orElse(null) : null;
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    void render(GuiGraphics graphics, ActiveRace race, int mouseX, int mouseY, List<Component> hint) {
        this.scroll = Math.clamp(this.scroll, 0, maxScroll(race.race()));
        RacePowers powers = ClientRaces.powers();
        int level = ClientProgress.get().level();
        int color = ARGB.opaque(race.race().color());
        PanelStyle.inset(graphics, this.left, this.top + VIEW_Y, WIDTH, VIEW_HEIGHT);
        graphics.fillGradient(this.left + 2, this.top + VIEW_Y + VIEW_HEIGHT / 3, this.left + WIDTH - 2, this.top + VIEW_Y + VIEW_HEIGHT - 2, 0, ARGB.color(48, race.race().color()));

        graphics.enableScissor(this.left + 2, this.top + VIEW_Y + 2, this.left + WIDTH - 2, this.top + VIEW_Y + VIEW_HEIGHT - 2);
        this.renderPaths(graphics, race.race(), powers, color);
        for (int index = 0; index < Math.min(COLUMNS.length, race.race().abilities().size()); index++) {
            Race.AbilityUnlock own = race.race().abilities().get(index);
            boolean unlocked = own.isUnlocked(race.stage(), level);
            this.renderNode(graphics, index, -1, true, unlocked ? color : PanelStyle.LOCKED, unlocked, !unlocked, this.isAt(index, -1, mouseX, mouseY), own.ability(), ItemStack.EMPTY);
            this.renderKey(graphics, race.race(), powers, own.ability(), index, -1);
        }
        int lastRow = -1;
        for (RaceNode node : race.race().tree()) {
            boolean known = powers.knows(node);
            boolean open = powers.canReach(node) && level >= node.level();
            boolean ready = powers.canLearn(race.race(), node, level);
            RacialAbility ability = node.ability().map(Race.AbilityUnlock::ability).orElseGet(() -> node.upgrade().flatMap(RaceNode.Upgrade::ability).orElse(null));
            this.renderNode(graphics, node.column(), node.row(), node.ability().isPresent(), known ? color : ready ? 0xFFFFE9A8 : open ? 0xFFA79DB8 : PanelStyle.LOCKED, known, !known && !open,
                this.isAt(node.column(), node.row(), mouseX, mouseY), ability, new ItemStack(node.icon().orElse(Items.PAPER.builtInRegistryHolder())));
            int x = this.nodeX(node.column());
            int y = this.nodeY(node.row());
            if (node.upgrade().isPresent()) {
                PanelStyle.draw(graphics, known || open ? "plus" : "plus_off", x + 3, y + 3, 9, 9);
            }
            if (!known) {
                graphics.drawString(this.font, Integer.toString(node.cost()), x + HALF + 5, y - 4, ready ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, true);
            } else if (node.ability().isPresent()) {
                this.renderKey(graphics, race.race(), powers, node.ability().get().ability(), node.column(), node.row());
            }
            if (node.row() != lastRow) {
                lastRow = node.row();
                PanelStyle.small(graphics, this.font, Component.translatable("gui.relicbound.race.tree.level", node.level()), this.left + 5, y - 3, level >= node.level() ? PanelStyle.TITLE : PanelStyle.BAD, true);
            }
        }
        graphics.disableScissor();

        int most = maxScroll(race.race());
        if (most > 0) {
            int track = VIEW_HEIGHT - 4;
            int bar = track * VIEW_HEIGHT / (VIEW_HEIGHT + most);
            PanelStyle.scrollbar(graphics, this.left + WIDTH - 5, this.top + VIEW_Y + 2, track, this.top + VIEW_Y + 2 + (track - bar) * this.scroll / most, bar, race.race().color());
        }
        this.renderKeys(graphics, race, powers, level, mouseX, mouseY, hint);
        this.describe(race, powers, level, mouseX, mouseY, hint);
    }

    private void renderPaths(GuiGraphics graphics, Race race, RacePowers powers, int color) {
        Map<String, RaceNode> byName = race.tree().stream().collect(Collectors.toMap(RaceNode::name, Function.identity(), (first, second) -> first));
        // Known ones last, so that they lie on top.
        for (boolean known : new boolean[] {false, true}) {
            for (RaceNode node : race.tree()) {
                if (node.requires().isEmpty() && known) {
                    this.renderPath(graphics, 1, -1, node.column(), node.row(), powers.knows(node) ? color : 0xFFB9AFC8);
                }
                for (String name : node.requires()) {
                    RaceNode from = byName.get(name);
                    if (from != null && powers.knows(from) == known) {
                        this.renderPath(graphics, from.column(), from.row(), node.column(), node.row(), !known ? 0xFF3B344A : powers.knows(node) ? color : 0xFFB9AFC8);
                    }
                }
            }
        }
    }

    /** Down to halfway, across, and down to the next. */
    private void renderPath(GuiGraphics graphics, int column1, int row1, int column2, int row2, int color) {
        int x1 = this.nodeX(column1);
        int x2 = this.nodeX(column2);
        int y1 = this.nodeY(row1);
        int y2 = this.nodeY(row2);
        int middle = (y1 + y2) / 2;
        graphics.fill(x1 - 1, y1, x1 + 1, middle, color);
        graphics.fill(Math.min(x1, x2) - 1, middle - 1, Math.max(x1, x2) + 1, middle + 1, color);
        graphics.fill(x2 - 1, middle, x2 + 1, y2, color);
    }

    /** @param power whether it is a new ability, which has a shape of its own */
    private void renderNode(GuiGraphics graphics, int column, int row, boolean power, int frame, boolean known, boolean veiled, boolean hovered, @Nullable RacialAbility ability, ItemStack icon) {
        int x = this.nodeX(column);
        int y = this.nodeY(row);
        int half = power ? HALF + 4 : HALF + 1;
        String shape = power ? "node_ability" : "node";
        PanelStyle.draw(graphics, shape + "_back", x - half, y - half, 2 * half, 2 * half, known ? ARGB.opaque(ARGB.scaleRGB(frame, 0.45F)) : hovered ? 0xFF54477A : 0xFF2C263A);
        PanelStyle.draw(graphics, shape, x - half, y - half, 2 * half, 2 * half, ability != null && ability == this.picked && known ? 0xFFFFFFFF : frame);
        if (ability != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, AbilityOverlay.icon(ability), x - 8, y - 8, 0, 0, 16, 16, 16, 16);
        } else {
            graphics.renderFakeItem(icon, x - 8, y - 8);
        }
        if (veiled) {
            graphics.fill(x - 8, y - 8, x + 8, y + 8, PanelStyle.VEIL);
        }
    }

    /** Which key an ability is on, next to its node. */
    private void renderKey(GuiGraphics graphics, Race race, RacePowers powers, RacialAbility ability, int column, int row) {
        int slot = powers.keyOf(race, ability);
        if (slot >= 0) {
            PanelStyle.small(graphics, this.font, ModKeys.raceKey(slot).getTranslatedKeyMessage(), this.nodeX(column) + HALF + 5, this.nodeY(row) - 3, PanelStyle.HIGHLIGHT, true);
        }
    }

    private void renderKeys(GuiGraphics graphics, ActiveRace race, RacePowers powers, int level, int mouseX, int mouseY, List<Component> hint) {
        int hovered = this.keyAt(mouseX, mouseY);
        for (int slot = 0; slot < RacePowers.SLOTS; slot++) {
            int x = this.keyX(slot);
            int y = this.top + KEYS_Y;
            Race.AbilityUnlock unlock = powers.onKey(race.race(), slot);
            boolean usable = unlock != null && unlock.isUnlocked(race.stage(), level);
            PanelStyle.draw(graphics, this.picked != null || slot == hovered ? "ability" : usable ? "ability_race" : "ability_wait", x - 1, y - 1, KEY_SIZE + 2, KEY_SIZE + 2);
            Component key = ModKeys.raceKey(slot).getTranslatedKeyMessage();
            if (unlock != null) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, AbilityOverlay.icon(unlock.ability()), x + 2, y + 2, 0, 0, 16, 16, 16, 16);
                if (!usable) {
                    graphics.fill(x + 2, y + 2, x + 18, y + 18, PanelStyle.VEIL);
                }
            }
            int width = this.font.width(key) + 5;
            PanelStyle.draw(graphics, "key", x + KEY_SIZE / 2 - width / 2, y - 11, width, 11);
            graphics.drawString(this.font, key, x + KEY_SIZE / 2 - width / 2 + 3, y - 9, PanelStyle.TITLE, false);
            if (slot == hovered && this.picked == null) {
                hint.add(unlock == null ? Component.translatable("gui.relicbound.race.tree.empty_key", key).withStyle(ChatFormatting.GRAY) : unlock.ability().displayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
        if (this.picked != null) {
            hint.add(this.picked.displayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE));
            hint.add(Component.translatable("gui.relicbound.race.tree.pick_key").withStyle(ChatFormatting.YELLOW));
        }
    }

    // --- Tooltips --------------------------------------------------------------------------------------------------

    private void describe(ActiveRace race, RacePowers powers, int level, int mouseX, int mouseY, List<Component> hint) {
        if (this.picked != null) {
            return;
        }
        Race.AbilityUnlock own = this.ownAt(race.race(), mouseX, mouseY);
        if (own != null) {
            this.describe(race, powers, own, "own", hint);
            if (!own.isUnlocked(race.stage(), level)) {
                hint.add((race.stage() < own.stage() ? Component.translatable("gui.relicbound.race.needs_form", race.race().formName(race.id(), own.stage()))
                    : Component.translatable("gui.relicbound.race.needs_level", own.level())).withStyle(ChatFormatting.RED));
            }
            this.describeKey(race, powers, own.ability(), hint);
            return;
        }
        RaceNode node = nodeAt(this, race.race(), mouseX, mouseY);
        if (node == null) {
            return;
        }
        node.ability().ifPresent(unlock -> this.describe(race, powers, unlock, "power", hint));
        node.trait().ifPresent(trait -> {
            hint.add(trait.displayName().copy().withStyle(ChatFormatting.WHITE));
            hint.add(Component.translatable("gui.relicbound.race.tree.kind.passive").withStyle(ChatFormatting.GOLD));
            hint.add(trait.description().copy().withStyle(ChatFormatting.GRAY));
        });
        node.upgrade().ifPresent(upgrade -> {
            hint.add(Component.translatable("gui.relicbound.race.tree.upgrade", upgrade.ability().map(RacialAbility::displayName).orElse(Component.empty())).withStyle(ChatFormatting.WHITE));
            hint.add(Component.translatable("gui.relicbound.race.tree.kind.upgrade").withStyle(ChatFormatting.AQUA));
            hint.add(Component.translatable("gui.relicbound.race.tree.upgrade.description", upgrade.power(), Math.round(upgrade.cooldown() * 100.0F), Math.round(upgrade.stamina() * 100.0F)).withStyle(ChatFormatting.GRAY));
        });
        if (powers.knows(node)) {
            if (node.ability().isPresent()) {
                this.describeKey(race, powers, node.ability().get().ability(), hint);
            } else {
                hint.add(Component.translatable("gui.relicbound.race.tree.learned").withStyle(ChatFormatting.GREEN));
            }
            return;
        }
        boolean ready = true;
        if (level < node.level()) {
            hint.add(Component.translatable("gui.relicbound.race.needs_level", node.level()).withStyle(ChatFormatting.RED));
            ready = false;
        }
        if (!powers.canReach(node)) {
            hint.add(Component.translatable("gui.relicbound.race.tree.locked").withStyle(ChatFormatting.RED));
            ready = false;
        }
        boolean affordable = powers.free(race.race(), level) >= node.cost();
        hint.add(Component.translatable(ready && affordable ? "gui.relicbound.race.tree.cost" : "gui.relicbound.race.tree.too_expensive", node.cost())
            .withStyle(!affordable ? ChatFormatting.RED : ready ? ChatFormatting.GREEN : ChatFormatting.GRAY));
    }

    private void describe(ActiveRace race, RacePowers powers, Race.AbilityUnlock unlock, String kind, List<Component> hint) {
        RacialAbility ability = unlock.ability();
        hint.add(ability.displayName().copy().withStyle(ChatFormatting.WHITE));
        hint.add(Component.translatable("gui.relicbound.race.tree.kind." + kind).withStyle(ChatFormatting.LIGHT_PURPLE));
        hint.add(ability.description().copy().withStyle(ChatFormatting.GRAY));
        RaceNode.Upgrade upgrade = powers.upgrade(race.race(), ability);
        hint.add((ability.isHeld() ? Component.translatable("gui.relicbound.race.cost_held", Math.round(ability.drainPerSecond() * (1.0F - upgrade.stamina())))
            : Component.translatable("gui.relicbound.race.cost", unlock.cost(upgrade), Math.round(AbilityCooldowns.totalTicks(Minecraft.getInstance().player, ability) / 20.0F))).withStyle(ChatFormatting.DARK_AQUA));
    }

    private void describeKey(ActiveRace race, RacePowers powers, RacialAbility ability, List<Component> hint) {
        int slot = powers.keyOf(race.race(), ability);
        if (slot >= 0) {
            hint.add(Component.translatable("gui.relicbound.race.tree.on_key", ModKeys.raceKey(slot).getTranslatedKeyMessage()).withStyle(ChatFormatting.GREEN));
        }
        hint.add(Component.translatable("gui.relicbound.race.tree.assign").withStyle(ChatFormatting.DARK_GRAY));
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    boolean mouseClicked(ActiveRace race, double mouseX, double mouseY) {
        int slot = this.keyAt(mouseX, mouseY);
        if (slot >= 0) {
            Race.AbilityUnlock there = ClientRaces.powers().onKey(race.race(), slot);
            if (this.picked != null) {
                ModNetwork.sendToServer(new RaceTreePacket(this.picked.name(), slot));
                this.picked = null;
            } else if (there != null) {
                this.picked = there.ability();
            }
            return true;
        }
        RacialAbility usable = this.usableAt(race, mouseX, mouseY);
        if (usable != null) {
            this.picked = this.picked == usable ? null : usable;
            return true;
        }
        this.picked = null;
        RaceNode node = nodeAt(this, race.race(), mouseX, mouseY);
        if (node == null || !ClientRaces.powers().canLearn(race.race(), node, ClientProgress.get().level())) {
            return false;
        }
        ModNetwork.sendToServer(new RaceTreePacket(node.name(), -1));
        return true;
    }

    /** Pressing one of the keys puts the ability under the mouse on it. */
    boolean keyPressed(ActiveRace race, KeyEvent event, double mouseX, double mouseY) {
        RacialAbility ability = this.picked != null ? this.picked : this.usableAt(race, mouseX, mouseY);
        for (int slot = 0; slot < RacePowers.SLOTS && ability != null; slot++) {
            if (ModKeys.raceKey(slot).matches(event)) {
                ModNetwork.sendToServer(new RaceTreePacket(ability.name(), slot));
                this.picked = null;
                return true;
            }
        }
        return false;
    }

    void scrollBy(double amount) {
        this.scroll -= (int) Math.round(amount * 18.0);
    }
}
