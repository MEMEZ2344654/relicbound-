package com.relicbound.client.primordial;

import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

/** A bit of an element. Stone falls, fire rises and dies down, water drips, wind circles, sparks jump, shadows creep, light floats up. */
public final class MoteParticle extends SimpleAnimatedParticle {
    private static final int LIGHT_FROM_WORLD_MIN = 7 << 4;

    private final PrimordialElement element;
    private final float size;
    private final float phase;

    private MoteParticle(PrimordialElement element, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z, sprites, 0.0F);
        this.element = element;
        this.phase = this.random.nextFloat() * Mth.TWO_PI;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.friction = 0.9F;
        this.hasPhysics = element == PrimordialElement.EARTH || element == PrimordialElement.WATER;
        int life = switch (element) {
            case EARTH -> 22;
            case FIRE -> 18;
            case WATER -> 20;
            case WIND -> 16;
            case LIGHTNING -> 7;
            case DARK -> 28;
            case LIGHT -> 26;
        };
        this.lifetime = life + this.random.nextInt(life / 2 + 1);
        this.gravity = switch (element) {
            case EARTH -> 0.45F;
            case WATER -> 0.35F;
            case FIRE -> -0.1F;
            case LIGHT -> -0.04F;
            case DARK -> 0.015F;
            default -> 0.0F;
        };
        this.size = this.quadSize * (element == PrimordialElement.WIND || element == PrimordialElement.DARK ? 1.35F : element == PrimordialElement.EARTH ? 0.8F : 1.0F)
            * (0.75F + this.random.nextFloat() * 0.5F);
        this.quadSize = this.size;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float left = 1.0F - (float) this.age / this.lifetime;
        switch (this.element) {
            case FIRE -> this.quadSize = this.size * left;
            case WIND -> {
                float angle = this.phase + this.age * 0.5F;
                this.xd += Mth.cos(angle) * 0.012F;
                this.zd += Mth.sin(angle) * 0.012F;
            }
            case LIGHTNING -> {
                this.xd += (this.random.nextFloat() - 0.5F) * 0.08F;
                this.yd += (this.random.nextFloat() - 0.5F) * 0.08F;
                this.zd += (this.random.nextFloat() - 0.5F) * 0.08F;
            }
            case DARK -> this.quadSize = this.size * (0.4F + 0.8F * left);
            case LIGHT -> this.quadSize = this.size * (0.6F + 0.4F * Mth.sin(this.phase + this.age * 0.7F));
            default -> {
            }
        }
    }

    /** Stone and water do not shine. */
    @Override
    public int getLightColor(float partialTick) {
        int bright = super.getLightColor(partialTick);
        return this.element == PrimordialElement.EARTH || this.element == PrimordialElement.WATER ? 0xF00000 | LIGHT_FROM_WORLD_MIN : bright;
    }

    public static void register(RegisterParticleProvidersEvent event) {
        for (PrimordialElement element : PrimordialElement.values()) {
            event.registerSpriteSet(ModParticles.of(element), sprites ->
                (options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new MoteParticle(element, level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
        }
    }
}
