package com.relicbound.client.screen;

import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.dungeon.DungeonDifficulty;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.dungeon.DungeonStatus;
import com.relicbound.dungeon.DungeonType;
import com.relicbound.item.ModItems;
import com.relicbound.network.EnterDungeonPacket;
import com.relicbound.network.EnterDungeonPacket.Action;
import com.relicbound.network.ModNetwork;
import com.relicbound.progression.ClientProgress;
import com.relicbound.progression.PlayerProgress;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The screen of a dungeon gate: dungeons on the left, difficulties on the right. If a dungeon is already open behind the
 * gate, it is marked and can be entered or given up. Opening another one replaces it, as long as nobody is inside.
 */
public final class DungeonGateScreen extends Screen {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 186;
    private static final int LIST_WIDTH = 100;
    private static final int CARD_HEIGHT = 40;
    private static final int DETAILS_X = 116;
    private static final int DETAILS_WIDTH = 156;
    private static final int ROWS_Y = 70;
    private static final int ROW_HEIGHT = 26;

    /** Remembered, so that the screen opens where the player left it. */
    private static DungeonType type = DungeonType.FORGOTTEN_CRYPT;
    private static DungeonDifficulty difficulty = DungeonDifficulty.NORMAL;

    private final ClientDungeon.Gate gate;
    private int left;
    private int top;
    private Button enterButton;
    private Button giveUpButton;

    public DungeonGateScreen(ClientDungeon.Gate gate) {
        super(Component.translatable("block.relicbound.dungeon_gate"));
        this.gate = gate;
        if (gate.open() != null) {
            type = gate.open().type();
            difficulty = gate.open().difficulty();
        }
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT) / 2;
        this.enterButton = this.addRenderableWidget(Button.builder(Component.empty(),
            button -> this.send(this.isOpenOneSelected() ? Action.JOIN : Action.OPEN)).bounds(this.left + DETAILS_X + DETAILS_WIDTH - 72, this.top + HEIGHT - 28, 72, 20).build(RelicButton::new));
        this.giveUpButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.gate.give_up"),
            button -> this.send(Action.CLOSE)).bounds(this.left + DETAILS_X, this.top + HEIGHT - 28, 72, 20).build(RelicButton::new));
    }

    private void send(Action action) {
        ModNetwork.sendToServer(new EnterDungeonPacket(this.gate.pos(), action, type, difficulty));
        this.onClose();
    }

    private boolean isOpen(DungeonType dungeon) {
        return this.gate.open() != null && this.gate.open().type() == dungeon;
    }

    private boolean isOpenOneSelected() {
        return this.isOpen(type) && this.gate.open().difficulty() == difficulty;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Item icon(DungeonType dungeon) {
        return switch (dungeon) {
            case FORGOTTEN_CRYPT -> ModItems.GRAVEBREAKER.get();
            case EMBER_FOUNDRY -> ModItems.CINDERMAUL.get();
            case HOLLOW_SANCTUM -> ModItems.HOLLOW_SCEPTER.get();
        };
    }

    private int keys() {
        return this.minecraft.player.getInventory().countItem(difficulty.key());
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        PanelStyle.panel(graphics, this.left, this.top, WIDTH, HEIGHT);
        PanelStyle.header(graphics, this.left, this.top, WIDTH);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean openOne = this.isOpenOneSelected();
        boolean blocked = this.gate.open() != null && this.gate.players() > 0;
        this.enterButton.setMessage(Component.translatable(openOne ? "gui.relicbound.gate.join" : "gui.relicbound.gate.open"));
        this.giveUpButton.visible = openOne;
        this.giveUpButton.active = !blocked;
        this.enterButton.active = openOne || !blocked && DungeonManager.mayOpen(this.minecraft.player, type, difficulty) && (this.keys() > 0 || this.minecraft.player.hasInfiniteMaterials());
        super.render(graphics, mouseX, mouseY, partialTick);
        PanelStyle.title(graphics, this.font, this.title, this.left + 8, this.top + 4);
        for (DungeonType dungeon : DungeonType.values()) {
            this.renderCard(graphics, dungeon, this.typeAt(mouseX, mouseY) == dungeon.ordinal());
        }
        PanelStyle.inset(graphics, this.left + DETAILS_X, this.top + 20, DETAILS_WIDTH, 134);
        graphics.fillGradient(this.left + DETAILS_X + 2, this.top + 22, this.left + DETAILS_X + DETAILS_WIDTH - 2, this.top + 66, ARGB.color(80, type.color()), 0);
        PanelStyle.title(graphics, this.font, type.displayName(), this.left + DETAILS_X + 6, this.top + 25);
        int y = 37;
        for (FormattedCharSequence line : this.font.split(type.description(), DETAILS_WIDTH - 12)) {
            graphics.drawString(this.font, line, this.left + DETAILS_X + 6, this.top + y, PanelStyle.TEXT_DIM, false);
            y += 10;
        }
        for (DungeonDifficulty row : DungeonDifficulty.values()) {
            this.renderDifficulty(graphics, row, this.difficultyAt(mouseX, mouseY) == row.ordinal());
        }
        if (openOne) {
            return;
        }
        if (this.enterButton.isHovered() && this.gate.open() != null) {
            graphics.setTooltipForNextFrame(this.font, this.font.split(Component.translatable(
                blocked ? "gui.relicbound.dungeon.in_use" : "gui.relicbound.gate.replaces", this.gate.open().type().displayName()), 180), mouseX, mouseY);
        }
        ItemStack key = new ItemStack(difficulty.key());
        int keys = this.keys();
        graphics.renderFakeItem(key, this.left + DETAILS_X, this.top + HEIGHT - 26);
        this.text(graphics, Component.translatable("gui.relicbound.gate.keys", keys), DETAILS_X + 20, HEIGHT - 22, keys > 0 ? PanelStyle.GOOD : PanelStyle.BAD);
        if (mouseX >= this.left + DETAILS_X && mouseX < this.left + DETAILS_X + 80 && mouseY >= this.top + HEIGHT - 28 && mouseY < this.top + HEIGHT - 8) {
            graphics.setTooltipForNextFrame(this.font, key, mouseX, mouseY);
        }
    }

    private void text(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(this.font, text, this.left + x, this.top + y, color, false);
    }

    private void renderCard(GuiGraphics graphics, DungeonType dungeon, boolean hovered) {
        int x = this.left + 8;
        int y = this.top + 20 + dungeon.ordinal() * (CARD_HEIGHT + 7);
        boolean selected = dungeon == type;
        boolean unlocked = DungeonManager.mayOpen(this.minecraft.player, dungeon, DungeonDifficulty.NORMAL);
        PanelStyle.row(graphics, x, y, LIST_WIDTH, CARD_HEIGHT, selected, hovered, dungeon.color());
        PanelStyle.slot(graphics, x + 5, y + 12);
        graphics.renderFakeItem(new ItemStack(icon(dungeon)), x + 5, y + 12);
        int line = y + 6;
        for (FormattedCharSequence part : this.font.split(dungeon.displayName(), LIST_WIDTH - 32)) {
            graphics.drawString(this.font, part, x + 26, line, PanelStyle.TEXT, false);
            line += 10;
        }
        graphics.drawString(this.font, Component.translatable("gui.relicbound.gate.level", dungeon.requiredLevel(DungeonDifficulty.NORMAL)), x + 26, line,
            unlocked ? PanelStyle.TEXT_DIM : PanelStyle.BAD, false);
    }

    private void renderDifficulty(GuiGraphics graphics, DungeonDifficulty row, boolean hovered) {
        int x = this.left + DETAILS_X + 5;
        int y = this.top + ROWS_Y + row.ordinal() * (ROW_HEIGHT + 1);
        boolean unlocked = DungeonManager.mayOpen(this.minecraft.player, type, row);
        PanelStyle.row(graphics, x, y, DETAILS_WIDTH - 10, ROW_HEIGHT, row == difficulty, hovered, row.color());
        graphics.drawString(this.font, row.displayName(), x + 5, y + 4, PanelStyle.TEXT, true);
        if (this.isOpen(type) && this.gate.open().difficulty() == row) {
            DungeonStatus open = this.gate.open();
            Component mark = Component.translatable("gui.relicbound.gate.is_open");
            graphics.drawString(this.font, mark, x + DETAILS_WIDTH - 15 - this.font.width(mark), y + 4, PanelStyle.HIGHLIGHT, false);
            graphics.drawString(this.font, Component.translatable("gui.relicbound.gate.state", open.lives(), open.brokenSeals(), open.seals(), this.gate.players()),
                x + 5, y + 15, PanelStyle.TEXT_DIM, false);
            return;
        }
        PlayerProgress progress = ClientProgress.get();
        int wins = progress.dungeonClears(type.recordName(row));
        Component right = wins > 0 ? Component.translatable("gui.relicbound.gate.wins", wins) : Component.translatable("gui.relicbound.gate.lives", row.lives());
        graphics.drawString(this.font, right, x + DETAILS_WIDTH - 15 - this.font.width(right), y + 4, wins > 0 ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
        DungeonDifficulty previous = DungeonType.previous(row);
        boolean needsWin = previous != null && progress.dungeonClears(type.recordName(previous)) == 0;
        Component need = !unlocked && needsWin && progress.level() >= type.requiredLevel(row) ? Component.translatable("gui.relicbound.gate.needs_win", previous.displayName())
            : Component.translatable("gui.relicbound.gate.level", type.requiredLevel(row));
        graphics.drawString(this.font, need, x + 5, y + 15, unlocked ? PanelStyle.TEXT_DIM : PanelStyle.BAD, false);
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    private int typeAt(double mouseX, double mouseY) {
        double y = mouseY - this.top - 20;
        int index = (int) (y / (CARD_HEIGHT + 7));
        return mouseX >= this.left + 8 && mouseX < this.left + 8 + LIST_WIDTH && y >= 0 && index < DungeonType.values().length && y % (CARD_HEIGHT + 7) < CARD_HEIGHT ? index : -1;
    }

    private int difficultyAt(double mouseX, double mouseY) {
        double y = mouseY - this.top - ROWS_Y;
        int index = (int) (y / (ROW_HEIGHT + 1));
        return mouseX >= this.left + DETAILS_X + 5 && mouseX < this.left + DETAILS_X + DETAILS_WIDTH - 5 && y >= 0 && index < DungeonDifficulty.values().length ? index : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        int clickedType = this.typeAt(event.x(), event.y());
        int clickedDifficulty = this.difficultyAt(event.x(), event.y());
        if (clickedType < 0 && clickedDifficulty < 0) {
            return false;
        }
        if (clickedType >= 0) {
            type = DungeonType.values()[clickedType];
        } else {
            difficulty = DungeonDifficulty.values()[clickedDifficulty];
        }
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
