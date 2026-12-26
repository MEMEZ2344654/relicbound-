package com.relicbound.client.screen;

import com.relicbound.ability.Ability;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.Relicbound;
import com.relicbound.armor.WornArmor;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.Artifacts;
import com.relicbound.artifact.ClientArtifacts;
import com.relicbound.client.ModKeys;
import com.relicbound.progression.Progression;
import com.relicbound.rarity.Gear;
import com.relicbound.skill.Skills;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shows the abilities of the worn armor, the held item, the chosen skill and worn artifacts next to the hotbar: the key when ready, or the seconds left. */
public final class AbilityOverlay {
    private static final int SIZE = 20;
    private static final int ICON_SIZE = 16;
    /** Distance from the middle of the screen, clear of the hotbar, the off hand and the attack indicator. */
    private static final int OFFSET_X = 122;

    private AbilityOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui || player.isSpectator()) {
            return;
        }
        int x = graphics.guiWidth() / 2 + OFFSET_X;
        float partialTick = delta.getGameTimeDeltaPartialTick(false);
        WornArmor worn = WornArmor.of(player);
        if (worn != null) {
            renderAbility(graphics, player, worn.set().ability(), ModKeys.ARMOR_ABILITY, x, partialTick);
        }
        Ability held = AbilityAffix.find(Gear.get(player.getMainHandItem()));
        if (held != null) {
            renderAbility(graphics, player, held, ModKeys.ITEM_ABILITY, x + SIZE + 3, partialTick);
        }
        Ability skill = Skills.equippedAbility(Progression.get(player));
        if (skill != null) {
            renderAbility(graphics, player, skill, ModKeys.SKILL_ABILITY, x + 2 * (SIZE + 3), partialTick);
        }
        for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
            ItemStack stack = Artifacts.worn(player, slot);
            if (stack.getItem() instanceof ArtifactItem item) {
                renderArtifact(graphics, player, stack, item, slot, x + slot * (SIZE + 3), partialTick);
            }
        }
    }

    /** Artifacts have a row of their own above the other abilities. */
    private static void renderArtifact(GuiGraphics graphics, Player player, ItemStack stack, ArtifactItem item, int slot, int x, float partialTick) {
        int y = graphics.guiHeight() - 2 * SIZE - 13;
        renderFrame(graphics, player, item.artifact().ability(), ModKeys.artifactKey(slot), x, y, partialTick, () -> graphics.renderFakeItem(stack, x + 2, y + 2));
        if (item.artifact() == Artifacts.GRAVE_LANTERN && ClientArtifacts.souls() > 0) {
            String souls = Integer.toString(ClientArtifacts.souls());
            Font font = Minecraft.getInstance().font;
            graphics.drawString(font, souls, x + SIZE - font.width(souls), y + SIZE - 8, 0xFFA8FFD0);
        }
    }

    private static void renderAbility(GuiGraphics graphics, Player player, Ability ability, KeyMapping key, int x, float partialTick) {
        int y = graphics.guiHeight() - SIZE - 1;
        renderFrame(graphics, player, ability, key, x, y, partialTick,
            () -> graphics.blit(RenderPipelines.GUI_TEXTURED, icon(ability), x + 2, y + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE));
    }

    private static void renderFrame(GuiGraphics graphics, Player player, Ability ability, KeyMapping key, int x, int y, float partialTick, Runnable icon) {
        Font font = Minecraft.getInstance().font;
        float cooldown = AbilityCooldowns.remaining(player, ability, partialTick);

        graphics.fill(x, y, x + SIZE, y + SIZE, 0xA0101218);
        graphics.renderOutline(x, y, SIZE, SIZE, cooldown > 0 ? 0xFF464F62 : 0xFFB98CFF);
        icon.run();

        if (cooldown > 0) {
            int covered = Mth.ceil(ICON_SIZE * cooldown);
            graphics.fill(x + 2, y + 2 + ICON_SIZE - covered, x + 2 + ICON_SIZE, y + 2 + ICON_SIZE, 0xB0000000);
            int seconds = Mth.ceil(cooldown * AbilityCooldowns.totalTicks(player, ability) / 20.0F);
            graphics.drawCenteredString(font, Integer.toString(seconds), x + SIZE / 2, y + 6, 0xFFFFFFFF);
        } else {
            graphics.drawCenteredString(font, key.getTranslatedKeyMessage(), x + SIZE / 2, y - 10, 0xFFDCC2FF);
        }
    }

    static Identifier icon(Ability ability) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/gui/ability/" + ability.name() + ".png");
    }
}
