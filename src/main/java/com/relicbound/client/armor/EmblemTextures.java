package com.relicbound.client.armor;

import com.mojang.blaze3d.platform.NativeImage;
import com.relicbound.Relicbound;
import com.relicbound.armor.Emblem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns emblems into textures laid out like the armor textures at twice their resolution, so an emblem pixel is half a
 * model pixel wide. The least recently used ones are dropped once there are many.
 */
public final class EmblemTextures {
    private static final int TEXTURE_SIZE = 128;
    private static final int CHEST_X = 44;
    private static final int CHEST_Y = 43;
    private static final int MAX_TEXTURES = 256;

    private static final Map<Long, Identifier> TEXTURES = new LinkedHashMap<>(64, 0.75F, true);

    private EmblemTextures() {
    }

    static Identifier get(long emblem) {
        return TEXTURES.computeIfAbsent(emblem, EmblemTextures::create);
    }

    /** Called between frames, when no texture is in use. */
    public static void removeUnused() {
        Iterator<Identifier> oldest = TEXTURES.values().iterator();
        while (TEXTURES.size() > MAX_TEXTURES && oldest.hasNext()) {
            Minecraft.getInstance().getTextureManager().release(oldest.next());
            oldest.remove();
        }
    }

    private static Identifier create(long emblem) {
        NativeImage image = new NativeImage(TEXTURE_SIZE, TEXTURE_SIZE, true);
        for (int y = 0; y < Emblem.SIZE; y++) {
            for (int x = 0; x < Emblem.SIZE; x++) {
                if (Emblem.isSet(emblem, x, y)) {
                    image.setPixel(CHEST_X + x, CHEST_Y + y, 0xFFFFFFFF);
                }
            }
        }
        Identifier id = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "emblem/" + Long.toHexString(emblem));
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, image));
        return id;
    }
}
