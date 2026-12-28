package com.relicbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.relicbound.Relicbound;
import com.relicbound.client.screen.CharacterScreen;
import com.relicbound.network.JournalActionPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.OpenArtifactsPacket;
import com.relicbound.network.UseAbilityPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Key bindings. Players can change them under Options, Controls. */
public final class ModKeys {
    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "main"));

    public static final KeyMapping ARMOR_ABILITY = key("armor_ability", GLFW.GLFW_KEY_V, 0);
    public static final KeyMapping ITEM_ABILITY = key("item_ability", GLFW.GLFW_KEY_R, 1);
    public static final KeyMapping SKILL_ABILITY = key("skill_ability", GLFW.GLFW_KEY_G, 2);
    public static final KeyMapping CHARACTER = key("character", GLFW.GLFW_KEY_K, 3);

    public static final KeyMapping ARTIFACTS = key("artifacts", GLFW.GLFW_KEY_B, 4);
    private static final List<KeyMapping> ARTIFACT_ABILITIES = List.of(
        key("artifact_1", GLFW.GLFW_KEY_Z, 5), key("artifact_2", GLFW.GLFW_KEY_H, 6), key("artifact_3", GLFW.GLFW_KEY_J, 7));

    public static final KeyMapping JOURNAL = key("journal", GLFW.GLFW_KEY_N, 8);

    private static final List<KeyMapping> RACE_ABILITIES = List.of(
        key("race_1", GLFW.GLFW_KEY_X, 9), key("race_2", GLFW.GLFW_KEY_C, 10), key("race_3", GLFW.GLFW_KEY_U, 11),
        key("race_4", GLFW.GLFW_KEY_Y, 12), key("race_5", GLFW.GLFW_KEY_I, 13));
    public static final KeyMapping MASTERY = key("mastery", GLFW.GLFW_KEY_LEFT_ALT, 14);
    private static final UseAbilityPacket.Source[] RACE_SOURCES =
        {UseAbilityPacket.Source.RACE_1, UseAbilityPacket.Source.RACE_2, UseAbilityPacket.Source.RACE_3,
            UseAbilityPacket.Source.RACE_4, UseAbilityPacket.Source.RACE_5};

    private static final UseAbilityPacket.Source[] ARTIFACT_SOURCES =
        {UseAbilityPacket.Source.ARTIFACT_1, UseAbilityPacket.Source.ARTIFACT_2, UseAbilityPacket.Source.ARTIFACT_3};

    /** Which of the racial abilities is being held. */
    private static final boolean[] RACE_HELD = new boolean[RACE_SOURCES.length];

    private ModKeys() {
    }

    private static KeyMapping key(String name, int defaultKey, int order) {
        return new KeyMapping("key.relicbound." + name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, defaultKey, CATEGORY, order);
    }

    /** The key for the ability of the artifact in a slot. */
    public static KeyMapping artifactKey(int slot) {
        return ARTIFACT_ABILITIES.get(slot);
    }

    /** The key for one of the abilities of the player's race. */
    public static KeyMapping raceKey(int index) {
        return RACE_ABILITIES.get(index);
    }

    static void register(RegisterKeyMappingsEvent event) {
        event.register(ARMOR_ABILITY);
        event.register(ITEM_ABILITY);
        event.register(SKILL_ABILITY);
        event.register(CHARACTER);
        event.register(ARTIFACTS);
        event.register(JOURNAL);
        event.register(MASTERY);
        ARTIFACT_ABILITIES.forEach(event::register);
        RACE_ABILITIES.forEach(event::register);
    }

    static void handlePresses() {
        while (ARMOR_ABILITY.consumeClick()) {
            use(UseAbilityPacket.Source.ARMOR);
        }
        while (ITEM_ABILITY.consumeClick()) {
            use(UseAbilityPacket.Source.HELD_ITEM);
        }
        while (MASTERY.consumeClick()) {
            use(UseAbilityPacket.Source.MASTERY);
        }
        while (SKILL_ABILITY.consumeClick()) {
            use(UseAbilityPacket.Source.SKILL);
        }
        while (CHARACTER.consumeClick()) {
            Minecraft.getInstance().setScreen(new CharacterScreen());
        }
        while (ARTIFACTS.consumeClick()) {
            ModNetwork.sendToServer(new OpenArtifactsPacket());
        }
        while (JOURNAL.consumeClick()) {
            ModNetwork.sendToServer(new JournalActionPacket(JournalActionPacket.Action.OPEN, ""));
        }
        for (int index = 0; index < RACE_ABILITIES.size(); index++) {
            while (RACE_ABILITIES.get(index).consumeClick()) {
                use(RACE_SOURCES[index]);
                RACE_HELD[index] = true;
            }
            // Opening a screen lets go of all keys, too.
            if (RACE_HELD[index] && !RACE_ABILITIES.get(index).isDown()) {
                RACE_HELD[index] = false;
                if (Minecraft.getInstance().player != null) {
                    ModNetwork.sendToServer(new UseAbilityPacket(RACE_SOURCES[index], true));
                }
            }
        }
        for (int slot = 0; slot < ARTIFACT_ABILITIES.size(); slot++) {
            while (ARTIFACT_ABILITIES.get(slot).consumeClick()) {
                use(ARTIFACT_SOURCES[slot]);
            }
        }
    }

    private static void use(UseAbilityPacket.Source source) {
        if (Minecraft.getInstance().player != null) {
            ModNetwork.sendToServer(new UseAbilityPacket(source));
        }
    }
}
