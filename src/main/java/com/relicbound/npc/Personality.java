package com.relicbound.npc;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** How an NPC talks, what they like to hear, and how they set their prices. */
public enum Personality implements StringRepresentable {
    CHEERFUL(Tone.JOKE, -0.05F),
    GRUMPY(Tone.BLUNT, 0.05F),
    SHY(Tone.KIND, 0.0F),
    GREEDY(Tone.BLUNT, 0.12F),
    DREAMY(Tone.KIND, 0.0F),
    BOASTFUL(Tone.JOKE, 0.0F);

    /** Ways to answer when an NPC asks something. */
    public enum Tone {
        KIND,
        JOKE,
        BLUNT;

        public String key() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static final Codec<Personality> CODEC = StringRepresentable.fromEnum(Personality::values);

    private final Tone likes;
    private final float markup;

    Personality(Tone likes, float markup) {
        this.likes = likes;
        this.markup = markup;
    }

    public Tone likes() {
        return this.likes;
    }

    /** Added to shop prices. */
    public float markup() {
        return this.markup;
    }

    public Component displayName() {
        return Component.translatable("personality.relicbound." + this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
