package com.relicbound.client.screen;

import com.relicbound.ability.Ability;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.Relicbound;
import com.relicbound.armor.WornArmor;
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

/** Shows the abilities of the worn armor, the held item and the chosen skill next to the hotbar: the key when ready, or the seconds left. */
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
    }

    private static void renderAbility(GuiGraphics graphics, Player player, Ability ability, KeyMapping key, int x, float partialTick) {
        Font font = Minecraft.getInstance().font;
        int y = graphics.guiHeight() - SIZE - 1;
        float cooldown = AbilityCooldowns.remaining(player, ability, partialTick);

        graphics.fill(x, y, x + SIZE, y + SIZE, 0xA0101218);
        graphics.renderOutline(x, y, SIZE, SIZE, cooldown > 0 ? 0xFF464F62 : 0xFFB98CFF);
        graphics.blit(RenderPipelines.GUI_TEXTURED, icon(ability), x + 2, y + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);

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
