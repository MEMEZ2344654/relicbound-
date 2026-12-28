package com.relicbound.client.screen;

import com.relicbound.client.ModKeys;
import com.relicbound.network.FallenPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.UseAbilityPacket;
import com.relicbound.soul.ClientFallen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** What players see while they are down, and who of the others is. */
public final class FallenOverlay {
    private static final int BAR = 140;
    private static final int GIVE_UP_TICKS = 30;

    /** Players this client has laid on the ground. */
    private static final Set<UUID> LYING = new HashSet<>();
    private static int jumpHeld;

    private FallenOverlay() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            LYING.clear();
            return;
        }
        for (Player player : minecraft.level.players()) {
            if (ClientFallen.find(player.getUUID()) != null) {
                player.setForcedPose(Pose.SWIMMING);
                LYING.add(player.getUUID());
            } else if (LYING.remove(player.getUUID())) {
                player.setForcedPose(null);
            }
        }
        if (ClientFallen.find(minecraft.player.getUUID()) == null || !minecraft.options.keyJump.isDown()) {
            jumpHeld = 0;
        } else if (++jumpHeld == GIVE_UP_TICKS) {
            ModNetwork.sendToServer(new UseAbilityPacket(UseAbilityPacket.Source.GIVE_UP));
        }
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || ClientFallen.all().isEmpty()) {
            return;
        }
        FallenPacket.Fallen own = ClientFallen.find(player.getUUID());
        if (own != null) {
            renderOwn(graphics, minecraft, own);
        } else if (minecraft.hitResult instanceof EntityHitResult hit && ClientFallen.find(hit.getEntity().getUUID()) instanceof FallenPacket.Fallen target) {
            int middle = graphics.guiWidth() / 2;
            int y = graphics.guiHeight() / 2 + 16;
            graphics.drawCenteredString(minecraft.font, Component.translatable("gui.relicbound.downed.hold", minecraft.options.keyUse.getTranslatedKeyMessage(), target.name()), middle, y, PanelStyle.TITLE);
            PanelStyle.goldBar(graphics, middle - 51, y + 11, 102, 11, target.progress(), 0x6CCB5A);
        }
        renderOthers(graphics, minecraft, player);
    }

    private static void renderOwn(GuiGraphics graphics, Minecraft minecraft, FallenPacket.Fallen own) {
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float share = (float) own.left() / Math.max(1, own.total());
        // The closer the end, the darker and the redder. It beats like a heart.
        float beat = 0.5F + 0.5F * Mth.sin((float) (Util.getMillis() / 160.0));
        int alpha = (int) (Mth.lerp(share, 190.0F, 90.0F) + 30.0F * beat);
        graphics.fillGradient(0, 0, width, height / 3, alpha << 24 | 0x4A0410, 0x004A0410);
        graphics.fillGradient(0, height * 2 / 3, width, height, 0x004A0410, alpha << 24 | 0x4A0410);

        int middle = width / 2;
        int y = height / 2 - 52;
        graphics.pose().pushMatrix();
        graphics.pose().translate(middle, y);
        graphics.pose().scale(2.0F, 2.0F);
        graphics.drawCenteredString(minecraft.font, Component.translatable("gui.relicbound.downed.title"), 0, 0, PanelStyle.BAD);
        graphics.pose().popMatrix();
        boolean helped = own.progress() > 0.0F;
        PanelStyle.goldBar(graphics, middle - BAR / 2, y + 22, BAR, 13, helped ? own.progress() : share, helped ? 0x6CCB5A : 0xD02A3A);
        graphics.drawCenteredString(minecraft.font, helped ? Component.translatable("gui.relicbound.downed.being_helped") : Component.translatable("gui.relicbound.downed.left", own.left() / 20 + 1), middle, y + 38, PanelStyle.TEXT);
        int line = y + 74;
        if (!own.gift().getString().isEmpty()) {
            graphics.drawCenteredString(minecraft.font, own.gift(), middle, line, PanelStyle.HIGHLIGHT);
            line += 11;
        }
        if (!own.item().getString().isEmpty()) {
            graphics.drawCenteredString(minecraft.font, Component.translatable("gui.relicbound.downed.use_item", ModKeys.ITEM_ABILITY.getTranslatedKeyMessage(), own.item()), middle, line, PanelStyle.GOOD);
            line += 11;
        }
        graphics.drawCenteredString(minecraft.font, Component.translatable("gui.relicbound.downed.give_up", minecraft.options.keyJump.getTranslatedKeyMessage()), middle, line, PanelStyle.TEXT_DIM);
    }

    private static void renderOthers(GuiGraphics graphics, Minecraft minecraft, LocalPlayer player) {
        int y = graphics.guiHeight() / 2 - 40;
        for (FallenPacket.Fallen one : ClientFallen.all()) {
            if (one.id().equals(player.getUUID())) {
                continue;
            }
            Component text = Component.translatable("gui.relicbound.downed.other", one.name(), Math.round(player.position().distanceTo(one.place())));
            int width = Math.max(86, minecraft.font.width(text) + 30);
            PanelStyle.plate(graphics, 0, y, width, 22, false, 0xD02A3A);
            graphics.drawString(minecraft.font, text, 6, y + 3, PanelStyle.TITLE, true);
            PanelStyle.bar(graphics, 6, y + 13, 70, 6, one.progress() > 0.0F ? one.progress() : (float) one.left() / Math.max(1, one.total()), one.progress() > 0.0F ? 0x6CCB5A : 0xD02A3A);
            y += 25;
        }
    }
}
