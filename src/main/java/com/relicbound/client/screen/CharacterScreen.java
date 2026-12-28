package com.relicbound.client.screen;

import com.relicbound.client.ModKeys;
import com.relicbound.config.ServerConfig;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.SpendPointsPacket;
import com.relicbound.network.SpendPointsPacket.Action;
import com.relicbound.progression.ClientProgress;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.PlayerStat;
import com.relicbound.progression.ProgressionEvents;
import com.relicbound.race.ClientRaces;
import com.relicbound.skill.Skill;
import com.relicbound.skill.SkillTree;
import com.relicbound.skill.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The character screen: stats on the first tab, one tab per skill tree, and defeated bosses on the last. It shows what the
 * server sent and asks for changes; the server decides.
 */
public final class CharacterScreen extends Screen {
    private static final int WIDTH = 256;
    private static final int HEIGHT = 200;
    private static final int TAB_WIDTH = 28;
    private static final int TAB_HEIGHT = 24;

    private static final int STATS_X = 84;
    private static final int STATS_Y = 60;
    private static final int STAT_HEIGHT = 15;
    private static final int STAT_BAR_WIDTH = 80;

    private static final int NODE_SIZE = 24;
    private static final int[] NODE_COLUMNS = {52, 128, 204};
    private static final int NODE_BOTTOM = 158;
    private static final int NODE_ROW_HEIGHT = 40;

    private static final int CHARACTER_TAB = 0;
    private static final int BOSS_TAB = SkillTree.values().length + 1;
    private static final int RACE_TAB = BOSS_TAB + 1;
    private static final int MASTERY_TAB = RACE_TAB + 1;
    private static final List<Item> TAB_ICONS =
        List.of(Items.PLAYER_HEAD, Items.IRON_SWORD, Items.BOW, Items.AMETHYST_SHARD, Items.IRON_PICKAXE, Items.WITHER_SKELETON_SKULL, Items.NETHER_STAR, Items.DIAMOND_SWORD);

    /** Remembered, so that the screen opens where the player left it. */
    private static int tab = CHARACTER_TAB;

    private int left;
    private int top;
    private Button resetButton;
    private RacePanel racePanel;
    private MasteryPanel masteryPanel;

    public CharacterScreen() {
        super(Component.translatable("gui.relicbound.character"));
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT - TAB_HEIGHT) / 2 + TAB_HEIGHT;
        this.resetButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.character.reset"),
            button -> this.send(Action.RESET, "", 0)).bounds(this.left + 8, this.top + 174, 68, 18).build(RelicButton::new));
        this.racePanel = new RacePanel(this.font, this.left, this.top, this::addRenderableWidget);
        this.masteryPanel = new MasteryPanel(this.font, this.left, this.top, this::addRenderableWidget);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static @Nullable SkillTree currentTree() {
        return tab > CHARACTER_TAB && tab < BOSS_TAB ? SkillTree.values()[tab - 1] : null;
    }

    private static Component tabTitle(int index) {
        if (index == CHARACTER_TAB) {
            return Component.translatable("gui.relicbound.character");
        }
        if (index == MASTERY_TAB) {
            return Component.translatable("gui.relicbound.mastery");
        }
        if (index == RACE_TAB) {
            return Component.translatable("gui.relicbound.race");
        }
        return index == BOSS_TAB ? Component.translatable("gui.relicbound.character.bosses") : SkillTree.values()[index - 1].displayName();
    }

    private void send(Action action, String target, int amount) {
        ModNetwork.sendToServer(new SpendPointsPacket(action, target, amount));
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        for (int index = 0; index <= MASTERY_TAB; index++) {
            boolean selected = index == tab;
            int x = this.left + 6 + index * (TAB_WIDTH + 2);
            int y = this.top - TAB_HEIGHT + (selected ? 0 : 3);
            if (!selected) {
                this.renderTab(graphics, index, x, y, false, this.tabAt(mouseX, mouseY) == index);
            }
        }
        PanelStyle.panel(graphics, this.left, this.top, WIDTH, HEIGHT);
        PanelStyle.header(graphics, this.left, this.top, WIDTH);
        // The chosen one lies over the frame.
        this.renderTab(graphics, tab, this.left + 6 + tab * (TAB_WIDTH + 2), this.top - TAB_HEIGHT - 3, true, false);
    }

    private void renderTab(GuiGraphics graphics, int index, int x, int y, boolean selected, boolean hovered) {
        PanelStyle.draw(graphics, selected ? "tab_selected" : "tab", x, y, TAB_WIDTH, selected ? TAB_HEIGHT + 3 : this.top - 2 - y, hovered ? 0xFFFFE6FF : 0xFFFFFFFF);
        graphics.renderFakeItem(index == RACE_TAB ? RacePanel.icon() : new ItemStack(TAB_ICONS.get(index)), x + 6, y + 4);
        if (!selected && !hovered) {
            graphics.fill(x + 2, y + 2, x + TAB_WIDTH - 2, this.top - 5, 0x50130F1C);
        }
    }

    private void inset(GuiGraphics graphics, int x, int y, int width, int height) {
        PanelStyle.inset(graphics, this.left + x, this.top + y, width, height);
    }

    private void text(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(this.font, text, this.left + x, this.top + y, color, false);
    }

    private void textRight(GuiGraphics graphics, Component text, int right, int y, int color) {
        this.text(graphics, text, right - this.font.width(text), y, color);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        PlayerProgress progress = ClientProgress.get();
        this.resetButton.visible = tab == CHARACTER_TAB;
        this.racePanel.setVisible(tab == RACE_TAB);
        this.masteryPanel.update(tab == MASTERY_TAB);
        this.resetButton.active = (!progress.stats().isEmpty() || !progress.skills().isEmpty() || !ClientRaces.powers().learned().isEmpty())
            && (this.minecraft.player.hasInfiniteMaterials() || this.minecraft.player.experienceLevel >= ServerConfig.RESET_COST.get());
        super.render(graphics, mouseX, mouseY, partialTick);

        PanelStyle.title(graphics, this.font, tabTitle(tab), this.left + 8, this.top + 4);
        List<Component> hint = new ArrayList<>();
        SkillTree tree = currentTree();
        if (tab == CHARACTER_TAB) {
            this.renderCharacter(graphics, progress, mouseX, mouseY, hint);
        } else if (tab == RACE_TAB) {
            this.racePanel.render(graphics, mouseX, mouseY, hint);
        } else if (tab == MASTERY_TAB) {
            this.masteryPanel.render(graphics, mouseX, mouseY, hint);
        } else if (tree != null) {
            this.renderTree(graphics, progress, tree, mouseX, mouseY, hint);
        } else {
            this.renderBosses(graphics, progress);
        }

        int hoveredTab = this.tabAt(mouseX, mouseY);
        if (hoveredTab >= 0) {
            hint.add(tabTitle(hoveredTab));
        }
        if (!hint.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, hint.stream().flatMap(line -> this.font.split(line, 190).stream()).toList(), mouseX, mouseY);
        }
    }

    private void renderCharacter(GuiGraphics graphics, PlayerProgress progress, int mouseX, int mouseY, List<Component> hint) {
        PanelStyle.stage(graphics, this.left + 8, this.top + 20, 68, 104, 0x8A6AE0);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, this.left + 9, this.top + 21, this.left + 75, this.top + 121, 42, 0.0625F,
            mouseX, mouseY, this.minecraft.player);

        this.text(graphics, ProgressOverlay.levelText(progress), STATS_X, 21, PanelStyle.HIGHLIGHT);
        int next = progress.xpGoal();
        Component xp = progress.isComplete() ? Component.translatable("gui.relicbound.character.max_level")
            : Component.translatable("gui.relicbound.character.xp", progress.xp(), next);
        this.textRight(graphics, xp, 248, 21, PanelStyle.TEXT_DIM);
        PanelStyle.goldBar(graphics, this.left + STATS_X, this.top + 31, 164, 11, progress.isComplete() ? 1.0F : (float) progress.xp() / next, 0xA06CF0);

        int free = progress.freeStatPoints();
        this.text(graphics, Component.translatable("gui.relicbound.character.stat_points", free), STATS_X, 46, free > 0 ? PanelStyle.GOOD : PanelStyle.TEXT_DIM);
        for (PlayerStat stat : PlayerStat.values()) {
            int y = STATS_Y + stat.ordinal() * STAT_HEIGHT;
            int points = progress.stat(stat);
            this.text(graphics, stat.displayName(), STATS_X, y, PanelStyle.TEXT);
            PanelStyle.bar(graphics, this.left + STATS_X + 54, this.top + y, STAT_BAR_WIDTH + 2, 8, (float) points / PlayerStat.MAX_POINTS, statColor(stat));
            this.textRight(graphics, Component.literal(Integer.toString(points)), STATS_X + 151, y, points > 0 ? PanelStyle.TEXT : PanelStyle.TEXT_DIM);
            boolean canAdd = free > 0 && points < PlayerStat.MAX_POINTS;
            boolean hovered = this.isPlusAt(stat, mouseX, mouseY);
            PanelStyle.draw(graphics, !canAdd ? "plus_off" : hovered ? "plus_hover" : "plus", this.left + STATS_X + 153, this.top + y - 2, 11, 11);
            if (mouseX >= this.left + STATS_X && mouseX < this.left + 250 && mouseY >= this.top + y - 3 && mouseY < this.top + y + STAT_HEIGHT - 3) {
                hint.add(stat.displayName().copy().withStyle(ChatFormatting.WHITE));
                hint.add(stat.description().copy().withStyle(ChatFormatting.GRAY));
                if (canAdd) {
                    hint.add(Component.translatable("gui.relicbound.character.add_five").withStyle(ChatFormatting.DARK_GRAY));
                }
            }
        }

        int freeSkills = progress.freeSkillPoints();
        this.text(graphics, Component.translatable("gui.relicbound.character.skill_points", freeSkills), STATS_X, 170, freeSkills > 0 ? PanelStyle.GOOD : PanelStyle.TEXT_DIM);
        Skill equipped = Skills.get(progress.equippedSkill());
        if (equipped != null && equipped.ability() != null) {
            this.text(graphics, Component.translatable("gui.relicbound.character.ability", ModKeys.SKILL_ABILITY.getTranslatedKeyMessage(), equipped.displayName()), STATS_X, 183, PanelStyle.TEXT_DIM);
        }
        this.text(graphics, Component.translatable("gui.relicbound.character.skills_known", progress.skills().size(), Skills.all().size()), 8, 128, PanelStyle.TEXT_DIM);
        this.text(graphics, Component.translatable("gui.relicbound.character.bosses_known", progress.bosses().size()), 8, 140, PanelStyle.TEXT_DIM);
        if (this.resetButton.isHovered()) {
            hint.add(Component.translatable("gui.relicbound.character.reset.hint", ServerConfig.RESET_COST.get()));
        }
    }

    private static int statColor(PlayerStat stat) {
        return switch (stat) {
            case STRENGTH -> 0xE0584A;
            case PRECISION -> 0xE8A23C;
            case VITALITY -> 0xE66A94;
            case STAMINA -> 0x6CCB5A;
            case AGILITY -> 0x4FC4C8;
            case WISDOM -> 0x7C8CF5;
            case LUCK -> 0xF0D050;
        };
    }

    private void renderTree(GuiGraphics graphics, PlayerProgress progress, SkillTree tree, int mouseX, int mouseY, List<Component> hint) {
        this.inset(graphics, 8, 20, 240, 158);
        graphics.fillGradient(this.left + 10, this.top + 70, this.left + 246, this.top + 176, 0, ARGB.color(48, tree.color()));
        int color = ARGB.opaque(tree.color());
        List<Skill> skills = Skills.in(tree);
        for (Skill skill : skills) {
            for (String name : skill.requires()) {
                Skill from = Skills.get(name);
                this.renderPath(graphics, from, skill, progress.knows(from) ? progress.knows(skill) ? color : 0xFFB9AFC8 : 0xFF3B344A);
            }
        }
        for (Skill skill : skills) {
            this.renderNode(graphics, progress, skill, color, this.isNodeAt(skill, mouseX, mouseY));
            if (this.isNodeAt(skill, mouseX, mouseY)) {
                this.describe(progress, skill, hint);
            }
        }
        int free = progress.freeSkillPoints();
        this.text(graphics, Component.translatable("gui.relicbound.character.skill_points", free), 8, 184, free > 0 ? PanelStyle.GOOD : PanelStyle.TEXT_DIM);
        this.textRight(graphics, Component.translatable("gui.relicbound.character.points_source"), 248, 184, PanelStyle.TEXT_DIM);
    }

    /** Goes up from one skill to halfway, across, and up to the next. */
    private void renderPath(GuiGraphics graphics, Skill from, Skill to, int color) {
        int x1 = this.left + NODE_COLUMNS[from.column()];
        int x2 = this.left + NODE_COLUMNS[to.column()];
        int y1 = this.top + nodeY(from);
        int y2 = this.top + nodeY(to);
        int middle = (y1 + y2) / 2;
        int edge = PanelStyle.DARK;
        graphics.fill(x1 - 2, middle, x1 + 2, y1, edge);
        graphics.fill(Math.min(x1, x2) - 2, middle - 2, Math.max(x1, x2) + 2, middle + 2, edge);
        graphics.fill(x2 - 2, y2, x2 + 2, middle, edge);
        graphics.fill(x1 - 1, middle, x1 + 1, y1, color);
        graphics.fill(Math.min(x1, x2) - 1, middle - 1, Math.max(x1, x2) + 1, middle + 1, color);
        graphics.fill(x2 - 1, y2, x2 + 1, middle, color);
    }

    private void renderNode(GuiGraphics graphics, PlayerProgress progress, Skill skill, int color, boolean hovered) {
        int x = this.left + NODE_COLUMNS[skill.column()] - NODE_SIZE / 2;
        int y = this.top + nodeY(skill) - NODE_SIZE / 2;
        boolean known = progress.knows(skill);
        boolean affordable = progress.canReach(skill) && progress.freeSkillPoints() >= skill.cost();
        int frame = known ? color : affordable ? 0xFFFFE9A8 : progress.canReach(skill) ? 0xFFA79DB8 : PanelStyle.LOCKED;
        // Abilities have another shape, so they stand out from passive skills.
        String shape = skill.ability() != null ? "node_ability" : "node";
        int outside = skill.ability() != null ? 4 : 1;
        int size = NODE_SIZE + 2 * outside;
        PanelStyle.draw(graphics, shape + "_back", x - outside, y - outside, size, size, known ? ARGB.opaque(ARGB.scaleRGB(color, 0.55F)) : hovered ? 0xFF54477A : 0xFF2C263A);
        PanelStyle.draw(graphics, shape, x - outside, y - outside, size, size, frame);
        if (skill.ability() != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, AbilityOverlay.icon(skill.ability()), x + 4, y + 4, 0, 0, 16, 16, 16, 16);
        } else {
            graphics.renderFakeItem(new ItemStack(skill.icon()), x + 4, y + 4);
        }
        if (!known && !progress.canReach(skill)) {
            graphics.fill(x + 3, y + 3, x + NODE_SIZE - 3, y + NODE_SIZE - 3, PanelStyle.VEIL);
        }
        if (!known) {
            graphics.drawString(this.font, Integer.toString(skill.cost()), x + NODE_SIZE + 7, y + 8, affordable ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
        } else if (skill.name().equals(progress.equippedSkill())) {
            Component key = ModKeys.SKILL_ABILITY.getTranslatedKeyMessage();
            graphics.drawString(this.font, key, x + NODE_SIZE + 7, y + 8, PanelStyle.HIGHLIGHT, false);
        }
    }

    private void describe(PlayerProgress progress, Skill skill, List<Component> hint) {
        hint.add(skill.displayName().copy().withStyle(skill.isMastery() ? ChatFormatting.GOLD : ChatFormatting.WHITE));
        if (skill.ability() != null) {
            hint.add(Component.translatable("gui.relicbound.character.is_ability", ModKeys.SKILL_ABILITY.getTranslatedKeyMessage()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        hint.add(skill.description().copy().withStyle(ChatFormatting.GRAY));
        if (progress.knows(skill)) {
            if (skill.ability() != null) {
                boolean equipped = skill.name().equals(progress.equippedSkill());
                hint.add(Component.translatable(equipped ? "gui.relicbound.character.equipped" : "gui.relicbound.character.equip").withStyle(ChatFormatting.GREEN));
            }
        } else if (!progress.canReach(skill)) {
            hint.add(Component.translatable("gui.relicbound.character.locked").withStyle(ChatFormatting.RED));
        } else {
            hint.add(Component.translatable("gui.relicbound.character.cost", skill.cost())
                .withStyle(progress.freeSkillPoints() >= skill.cost() ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
    }

    private void renderBosses(GuiGraphics graphics, PlayerProgress progress) {
        this.inset(graphics, 8, 20, 240, 158);
        List<EntityType<?>> bosses = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ProgressionEvents.BOSSES).forEach((Holder<EntityType<?>> holder) -> bosses.add(holder.value()));
        bosses.sort(Comparator.comparing(type -> EntityType.getKey(type).toString()));
        int y = 25;
        // More bosses, for example from data packs, move closer together.
        int step = Math.clamp(150 / Math.max(1, bosses.size()), 9, 16);
        for (EntityType<?> boss : bosses) {
            int kills = progress.bossKills(EntityType.getKey(boss).toString());
            if (bosses.indexOf(boss) % 2 == 0) {
                graphics.fill(this.left + 10, this.top + y - 2, this.left + 246, this.top + y + step - 2, 0x18FFFFFF);
            }
            PanelStyle.draw(graphics, "gem", this.left + 11, this.top + y + step / 2 - 6, 9, 7, kills > 0 ? 0xFFFFE27A : 0xFF6A6078);
            this.text(graphics, boss.getDescription(), 22, y + 1, kills > 0 ? PanelStyle.TEXT : PanelStyle.TEXT_DIM);
            this.textRight(graphics, kills > 0 ? this.killText(progress, boss, kills)
                : Component.translatable("gui.relicbound.character.not_defeated"), 240, y + 1, kills > 0 ? PanelStyle.GOOD : PanelStyle.TEXT_DIM);
            y += step;
        }
        this.text(graphics, Component.translatable("gui.relicbound.character.boss_reward"), 8, 184, PanelStyle.TEXT_DIM);
    }

    private Component killText(PlayerProgress progress, EntityType<?> boss, int kills) {
        int echo = progress.echo(EntityType.getKey(boss).getPath());
        Component text = Component.translatable("gui.relicbound.character.kills", kills);
        return echo > 0 ? Component.translatable("gui.relicbound.character.echo", Component.translatable("enchantment.level." + echo), text) : text;
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    private static int nodeY(Skill skill) {
        return NODE_BOTTOM - skill.row() * NODE_ROW_HEIGHT;
    }

    private boolean isNodeAt(Skill skill, double mouseX, double mouseY) {
        return Math.abs(mouseX - this.left - NODE_COLUMNS[skill.column()]) <= NODE_SIZE / 2.0
            && Math.abs(mouseY - this.top - nodeY(skill)) <= NODE_SIZE / 2.0;
    }

    private boolean isPlusAt(PlayerStat stat, double mouseX, double mouseY) {
        double x = mouseX - this.left - STATS_X - 154;
        double y = mouseY - this.top - STATS_Y - stat.ordinal() * STAT_HEIGHT + 1;
        return x >= 0 && x < 10 && y >= 0 && y < 10;
    }

    private int tabAt(double mouseX, double mouseY) {
        double x = mouseX - this.left - 6;
        double y = mouseY - this.top;
        int index = (int) (x / (TAB_WIDTH + 2));
        return x >= 0 && y >= -TAB_HEIGHT && y < 0 && index <= MASTERY_TAB ? index : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        int clickedTab = this.tabAt(event.x(), event.y());
        if (clickedTab >= 0) {
            tab = clickedTab;
            return this.click();
        }
        if (tab == RACE_TAB && this.racePanel.mouseClicked(event.x(), event.y()) || tab == MASTERY_TAB && this.masteryPanel.mouseClicked(event.x(), event.y())) {
            return this.click();
        }
        PlayerProgress progress = ClientProgress.get();
        if (tab == CHARACTER_TAB) {
            for (PlayerStat stat : PlayerStat.values()) {
                if (this.isPlusAt(stat, event.x(), event.y()) && progress.freeStatPoints() > 0) {
                    this.send(Action.ADD_STAT, stat.getSerializedName(), event.hasShiftDown() ? 5 : 1);
                    return this.click();
                }
            }
        }
        SkillTree tree = currentTree();
        if (tree != null) {
            for (Skill skill : Skills.in(tree)) {
                if (this.isNodeAt(skill, event.x(), event.y())) {
                    this.send(progress.knows(skill) ? Action.EQUIP_SKILL : Action.LEARN_SKILL, skill.name(), 0);
                    return this.click();
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return tab == RACE_TAB && this.racePanel.mouseScrolled(scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void removed() {
        super.removed();
        this.racePanel.close();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        double mouseX = this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        double mouseY = this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        if (tab == RACE_TAB && this.racePanel.keyPressed(event, mouseX, mouseY)) {
            return this.click();
        }
        // The key that opens the screen, or the inventory key, also closes it.
        if (ModKeys.CHARACTER.matches(event) || this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private boolean click() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        return true;
    }
}
