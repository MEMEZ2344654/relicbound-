package com.relicbound.client.screen;

import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.dungeon.DungeonDifficulty;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.dungeon.DungeonStatus;
import com.relicbound.dungeon.DungeonType;
import com.relicbound.item.ModItems;
import com.relicbound.network.EnterDungeonPacket;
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
 * gate, it shows that one instead and offers to join.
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
        Component label = Component.translatable(this.gate.open() == null ? "gui.relicbound.gate.open" : "gui.relicbound.gate.join");
        this.enterButton = this.addRenderableWidget(Button.builder(label, button -> {
            ModNetwork.sendToServer(new EnterDungeonPacket(this.gate.pos(), this.gate.open() != null, type, difficulty));
            this.onClose();
        }).bounds(this.left + DETAILS_X + DETAILS_WIDTH - 72, this.top + HEIGHT - 28, 72, 20).build());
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
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean open = this.gate.open() != null;
        this.enterButton.active = open || DungeonManager.mayOpen(this.minecraft.player, type, difficulty) && (this.keys() > 0 || this.minecraft.player.hasInfiniteMaterials());
        super.render(graphics, mouseX, mouseY, partialTick);
        this.text(graphics, this.title, 8, 7, PanelStyle.TEXT);
        for (DungeonType dungeon : DungeonType.values()) {
            this.renderCard(graphics, dungeon, !open && this.typeAt(mouseX, mouseY) == dungeon.ordinal());
        }
        PanelStyle.inset(graphics, this.left + DETAILS_X, this.top + 20, DETAILS_WIDTH, 134);
        this.text(graphics, type.displayName(), DETAILS_X + 6, 25, PanelStyle.TEXT);
        int y = 37;
        for (FormattedCharSequence line : this.font.split(type.description(), DETAILS_WIDTH - 12)) {
            graphics.drawString(this.font, line, this.left + DETAILS_X + 6, this.top + y, PanelStyle.TEXT_DIM, false);
            y += 10;
        }
        if (open) {
            this.renderOpen(graphics, this.gate.open());
            return;
        }
        for (DungeonDifficulty row : DungeonDifficulty.values()) {
            this.renderDifficulty(graphics, row, this.difficultyAt(mouseX, mouseY) == row.ordinal());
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
        PanelStyle.box(graphics, x, y, LIST_WIDTH, CARD_HEIGHT, selected ? 0xFF3A3357 : hovered ? 0xFF323A4C : 0xFF20242E,
            selected ? ARGB.opaque(dungeon.color()) : PanelStyle.LIGHT, selected ? ARGB.opaque(dungeon.color()) : PanelStyle.DARK);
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
        int frame = row == difficulty ? ARGB.opaque(row.color()) : 0xFF3A4150;
        PanelStyle.box(graphics, x, y, DETAILS_WIDTH - 10, ROW_HEIGHT, row == difficulty ? 0xFF2A2F3D : hovered ? 0xFF252A36 : 0xFF1C2029, frame, frame);
        graphics.drawString(this.font, row.displayName(), x + 5, y + 4, PanelStyle.TEXT, false);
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

    private void renderOpen(GuiGraphics graphics, DungeonStatus open) {
        int y = ROWS_Y + 6;
        this.text(graphics, Component.translatable("gui.relicbound.gate.in_progress"), DETAILS_X + 6, y, PanelStyle.HIGHLIGHT);
        this.text(graphics, open.difficulty().displayName(), DETAILS_X + 6, y + 14, PanelStyle.TEXT);
        this.text(graphics, Component.translatable("gui.relicbound.gate.players", this.gate.players()), DETAILS_X + 6, y + 28, PanelStyle.TEXT_DIM);
        this.text(graphics, Component.translatable("gui.relicbound.gate.lives", open.lives()), DETAILS_X + 6, y + 40, PanelStyle.TEXT_DIM);
        this.text(graphics, Component.translatable("gui.relicbound.dungeon.seals", open.brokenSeals(), open.seals()), DETAILS_X + 6, y + 52, PanelStyle.TEXT_DIM);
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
        if (this.gate.open() != null) {
            return false;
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
