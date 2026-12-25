package com.relicbound.client.screen;

import com.relicbound.Relicbound;
import com.relicbound.armor.WornArmor;
import com.relicbound.armor.ability.ArmorAbility;
import com.relicbound.client.ModKeys;
import com.relicbound.config.ServerConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Shows the worn set's ability next to the hotbar: its key when ready, or the seconds left while it recharges. */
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
        WornArmor worn = WornArmor.of(player);
        if (worn == null) {
            return;
        }

        ArmorAbility ability = worn.set().ability();
        int x = graphics.guiWidth() / 2 + OFFSET_X;
        int y = graphics.guiHeight() - SIZE - 1;
        float cooldown = player.getCooldowns().getCooldownPercent(WornArmor.cooldownItem(player), delta.getGameTimeDeltaPartialTick(false));

        graphics.fill(x, y, x + SIZE, y + SIZE, 0xA0101218);
        graphics.renderOutline(x, y, SIZE, SIZE, cooldown > 0 ? 0xFF464F62 : 0xFFB98CFF);
        graphics.blit(RenderPipelines.GUI_TEXTURED, icon(ability), x + 2, y + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);

        if (cooldown > 0) {
            int covered = Mth.ceil(ICON_SIZE * cooldown);
            graphics.fill(x + 2, y + 2 + ICON_SIZE - covered, x + 2 + ICON_SIZE, y + 2 + ICON_SIZE, 0xB0000000);
            int seconds = Mth.ceil(cooldown * ability.cooldownTicks() * ServerConfig.ABILITY_COOLDOWN.get() / 20.0);
            graphics.drawCenteredString(minecraft.font, Integer.toString(seconds), x + SIZE / 2, y + 6, 0xFFFFFFFF);
        } else {
            Component key = ModKeys.ARMOR_ABILITY.getTranslatedKeyMessage();
            graphics.drawCenteredString(minecraft.font, key, x + SIZE / 2, y - 10, 0xFFDCC2FF);
        }
    }

    static Identifier icon(ArmorAbility ability) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/gui/ability/" + ability.name() + ".png");
    }
}
