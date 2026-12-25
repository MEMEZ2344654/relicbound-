package com.relicbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.relicbound.Relicbound;
import com.relicbound.client.screen.CharacterScreen;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.UseAbilityPacket;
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

    public static final KeyMapping ARMOR_ABILITY = key("armor_ability", GLFW.GLFW_KEY_V, 0);
    public static final KeyMapping ITEM_ABILITY = key("item_ability", GLFW.GLFW_KEY_R, 1);
    public static final KeyMapping SKILL_ABILITY = key("skill_ability", GLFW.GLFW_KEY_G, 2);
    public static final KeyMapping CHARACTER = key("character", GLFW.GLFW_KEY_K, 3);

    private ModKeys() {
    }

    private static KeyMapping key(String name, int defaultKey, int order) {
        return new KeyMapping("key.relicbound." + name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, defaultKey, CATEGORY, order);
    }

    static void register(RegisterKeyMappingsEvent event) {
        event.register(ARMOR_ABILITY);
        event.register(ITEM_ABILITY);
        event.register(SKILL_ABILITY);
        event.register(CHARACTER);
    }

    static void handlePresses() {
        while (ARMOR_ABILITY.consumeClick()) {
            use(UseAbilityPacket.Source.ARMOR);
        }
        while (ITEM_ABILITY.consumeClick()) {
            use(UseAbilityPacket.Source.HELD_ITEM);
        }
        while (SKILL_ABILITY.consumeClick()) {
            use(UseAbilityPacket.Source.SKILL);
        }
        while (CHARACTER.consumeClick()) {
            Minecraft.getInstance().setScreen(new CharacterScreen());
        }
    }

    private static void use(UseAbilityPacket.Source source) {
        if (Minecraft.getInstance().player != null) {
            ModNetwork.sendToServer(new UseAbilityPacket(source));
        }
    }
}
