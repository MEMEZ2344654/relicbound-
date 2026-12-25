package com.relicbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.relicbound.Relicbound;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.UseArmorAbilityPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** Key bindings. Players can change them under Options, Controls. */
public final class ModKeys {
    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "main"));

    public static final KeyMapping ARMOR_ABILITY = new KeyMapping(
        "key.relicbound.armor_ability", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY, 0);

    private ModKeys() {
    }

    static void register(RegisterKeyMappingsEvent event) {
        event.register(ARMOR_ABILITY);
    }

    static void handlePresses() {
        while (ARMOR_ABILITY.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ModNetwork.sendToServer(new UseArmorAbilityPacket());
            }
        }
    }
}
