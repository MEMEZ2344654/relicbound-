package com.relicbound.client.primordial;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Draws simple solids into a buffer. Every primordial item has one texture sheet: four materials next to each other, and below
 * them the following frames of their animation.
 */
final class Brush {
    static final int MATERIALS = 4;
    static final int FRAMES = 8;
    private static final int FULL_LIGHT = 0xF000F0;
    /** Keeps neighbors in the sheet from showing at the edges. */
    private static final float INSET = 0.004F;

    private final PoseStack.Pose pose;
    private final VertexConsumer buffer;
    private final int worldLight;
    private final int overlay;
    private final int frame;
    private int material;
    private int light;
    private int color = -1;
    private boolean glowing;

    Brush(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int frame) {
        this.pose = pose;
        this.buffer = buffer;
        this.worldLight = light;
        this.light = light;
        this.overlay = overlay;
        this.frame = frame;
    }

    /** Uses one of the materials from now on. Glowing ones are bright in the dark. */
    Brush with(int newMaterial, boolean glows) {
        this.material = newMaterial;
        this.glowing = glows;
        this.light = glows ? FULL_LIGHT : this.worldLight;
        this.color = -1;
        return this;
    }

    Brush alpha(float alpha) {
        this.color = Mth.clamp((int) (alpha * 255.0F), 0, 255) << 24 | 0xFFFFFF;
        return this;
    }

    private void vertex(Vector3f spot, float u, float v, Vector3f normal) {
        float across = (this.material + INSET * MATERIALS + u * (1.0F - 2.0F * INSET * MATERIALS)) / MATERIALS;
        float down = (this.frame + INSET * FRAMES + v * (1.0F - 2.0F * INSET * FRAMES)) / FRAMES;
        this.buffer.addVertex(this.pose, spot).setColor(this.color).setUv(across, down).setOverlay(this.overlay).setLight(this.light)
            .setNormal(this.pose, normal.x, normal.y, normal.z);
    }

    void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
        this.quad(a, b, c, d, 0.0F, 0.0F, 1.0F, 1.0F);
    }

    void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u0, float v0, float u1, float v1) {
        Vector3f normal = new Vector3f(c).sub(a).cross(new Vector3f(d).sub(b));
        if (normal.lengthSquared() < 1.0E-12F) {
            return;
        }
        normal.normalize();
        if (this.glowing) {
            // What shines has no dark side.
            normal.lerp(new Vector3f(0.0F, 1.0F, 0.0F), 0.75F).normalize();
        }
        this.vertex(a, u0, v0, normal);
        this.vertex(b, u0, v1, normal);
        this.vertex(c, u1, v1, normal);
        this.vertex(d, u1, v0, normal);
    }

    void box(float x, float y, float z, float halfX, float halfY, float halfZ, Quaternionf turn) {
        Vector3f[] corners = new Vector3f[8];
        for (int corner = 0; corner < 8; corner++) {
            corners[corner] = turn.transform(new Vector3f((corner & 1) == 0 ? -halfX : halfX, (corner & 2) == 0 ? -halfY : halfY, (corner & 4) == 0 ? -halfZ : halfZ)).add(x, y, z);
        }
        float wide = Math.min(1.0F, halfX * 4.0F);
        float high = Math.min(1.0F, halfY * 4.0F);
        float deep = Math.min(1.0F, halfZ * 4.0F);
        this.quad(corners[3], corners[1], corners[0], corners[2], 0.0F, 0.0F, wide, high);
        this.quad(corners[6], corners[4], corners[5], corners[7], 0.0F, 0.0F, wide, high);
        this.quad(corners[2], corners[0], corners[4], corners[6], 0.0F, 0.0F, deep, high);
        this.quad(corners[7], corners[5], corners[1], corners[3], 0.0F, 0.0F, deep, high);
        this.quad(corners[2], corners[6], corners[7], corners[3], 0.0F, 0.0F, wide, deep);
        this.quad(corners[4], corners[0], corners[1], corners[5], 0.0F, 0.0F, wide, deep);
    }

    void box(float x, float y, float z, float halfX, float halfY, float halfZ) {
        this.box(x, y, z, halfX, halfY, halfZ, new Quaternionf());
    }

    /** A crystal with a long tip and a short one. It grows from {@code base} along the direction. */
    void crystal(Vector3f base, Vector3f direction, float length, float radius, int sides) {
        Vector3f along = new Vector3f(direction).normalize();
        Quaternionf turn = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), along);
        Vector3f tip = new Vector3f(along).mul(length).add(base);
        Vector3f foot = new Vector3f(along).mul(-length * 0.12F).add(base);
        Vector3f[] low = new Vector3f[sides];
        Vector3f[] high = new Vector3f[sides];
        for (int side = 0; side < sides; side++) {
            float angle = Mth.TWO_PI * side / sides;
            low[side] = turn.transform(new Vector3f(Mth.cos(angle) * radius * 0.75F, 0.0F, Mth.sin(angle) * radius * 0.75F)).add(base);
            high[side] = turn.transform(new Vector3f(Mth.cos(angle) * radius, length * 0.6F, Mth.sin(angle) * radius)).add(base);
        }
        for (int side = 0; side < sides; side++) {
            int next = (side + 1) % sides;
            float u0 = (float) side / sides;
            float u1 = (float) (side + 1) / sides;
            this.quad(high[side], high[next], low[next], low[side], u0, 0.35F, u1, 0.9F);
            this.quad(tip, new Vector3f(tip), high[next], high[side], u0, 0.0F, u1, 0.35F);
            this.quad(low[side], low[next], foot, new Vector3f(foot), u0, 0.9F, u1, 1.0F);
        }
    }

    /** A rough stone. The same number always gives the same shape. */
    void rock(float x, float y, float z, float sizeX, float sizeY, float sizeZ, int shape, Quaternionf turn) {
        int sides = 7;
        float[] heights = {-1.0F, -0.45F, 0.35F, 1.0F};
        float[] widths = {0.45F, 0.95F, 0.9F, 0.4F};
        Vector3f[][] rings = new Vector3f[heights.length][sides];
        for (int ring = 0; ring < heights.length; ring++) {
            for (int side = 0; side < sides; side++) {
                float angle = Mth.TWO_PI * side / sides + ring * 0.3F;
                float rough = 0.8F + 0.35F * noise(shape * 31 + ring * 7 + side);
                rings[ring][side] = turn.transform(new Vector3f(Mth.cos(angle) * widths[ring] * rough * sizeX, (heights[ring] + 0.25F * (noise(shape * 17 + ring + side * 5) - 0.5F)) * sizeY,
                    Mth.sin(angle) * widths[ring] * rough * sizeZ)).add(x, y, z);
            }
        }
        this.skin(rings, true);
    }

    private static float noise(int seed) {
        float value = Mth.sin(seed * 12.9898F) * 43758.547F;
        return value - Mth.floor(value);
    }

    /** A ball. How far its surface is from the middle can move with time. */
    void ball(float x, float y, float z, float radius, float wobble, float time) {
        int rows = 7;
        int sides = 10;
        Vector3f[][] rings = new Vector3f[rows + 1][sides];
        for (int row = 0; row <= rows; row++) {
            float down = Mth.PI * row / rows;
            for (int side = 0; side < sides; side++) {
                float angle = Mth.TWO_PI * side / sides;
                float size = radius * (1.0F + wobble * Mth.sin(time * 2.1F + down * 4.0F + angle * 2.0F));
                rings[row][side] = new Vector3f(Mth.sin(down) * Mth.cos(angle) * size + x, -Mth.cos(down) * size + y, Mth.sin(down) * Mth.sin(angle) * size + z);
            }
        }
        this.skin(rings, false);
    }

    private void skin(Vector3f[][] rings, boolean caps) {
        int sides = rings[0].length;
        for (int ring = 0; ring + 1 < rings.length; ring++) {
            for (int side = 0; side < sides; side++) {
                int next = (side + 1) % sides;
                // The texture goes there and back, so that there is no seam.
                float u0 = 1.0F - Math.abs(1.0F - 2.0F * side / sides);
                float u1 = 1.0F - Math.abs(1.0F - 2.0F * (side + 1) / sides);
                this.quad(rings[ring + 1][side], rings[ring + 1][next], rings[ring][next], rings[ring][side], u0, 1.0F - (ring + 1.0F) / (rings.length - 1), u1,
                    1.0F - (float) ring / (rings.length - 1));
            }
        }
        if (caps) {
            this.cap(rings[0], false);
            this.cap(rings[rings.length - 1], true);
        }
    }

    private void cap(Vector3f[] ring, boolean up) {
        Vector3f middle = new Vector3f();
        for (Vector3f spot : ring) {
            middle.add(spot);
        }
        middle.div(ring.length);
        for (int side = 0; side < ring.length; side++) {
            Vector3f here = ring[side];
            Vector3f next = ring[(side + 1) % ring.length];
            this.quad(middle, new Vector3f(middle), up ? next : here, up ? here : next, 0.2F, 0.2F, 0.8F, 0.8F);
        }
    }

    /** A flat band with a second side at a right angle, so that it can be seen from everywhere. The widths belong to the points. */
    void ribbon(List<Vector3f> points, float width, boolean tapered) {
        for (int turn = 0; turn < 2; turn++) {
            Vector3f lastLeft = null;
            Vector3f lastRight = null;
            for (int index = 0; index < points.size(); index++) {
                Vector3f here = points.get(index);
                Vector3f way = new Vector3f(points.get(Math.min(index + 1, points.size() - 1))).sub(points.get(Math.max(index - 1, 0))).normalize();
                Vector3f side = way.cross(Math.abs(way.y) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f()).normalize();
                if (turn == 1) {
                    side = way.cross(side, new Vector3f()).normalize();
                }
                float share = (float) index / (points.size() - 1);
                side.mul(width * (tapered ? Mth.sin(Mth.PI * share) : 1.0F) / 2.0F);
                Vector3f left = new Vector3f(here).add(side);
                Vector3f right = new Vector3f(here).sub(side);
                if (lastLeft != null) {
                    float before = (float) (index - 1) / (points.size() - 1);
                    this.quad(lastLeft, left, right, lastRight, 0.0F, before, 1.0F, share);
                }
                lastLeft = left;
                lastRight = right;
            }
        }
    }

    /** A flame: two crossing blades that bend and lick upward. */
    void flame(Vector3f foot, Vector3f direction, float height, float width, float time) {
        int parts = 4;
        for (int turn = 0; turn < 2; turn++) {
            Vector3f side = turn == 0 ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 0.0F, 1.0F);
            Vector3f lastLeft = null;
            Vector3f lastRight = null;
            for (int part = 0; part <= parts; part++) {
                float share = (float) part / parts;
                float bend = Mth.sin(time * 5.0F + share * 4.0F + foot.y * 9.0F) * 0.25F * share * width;
                Vector3f middle = new Vector3f(direction).mul(height * share).add(foot).add(bend, 0.0F, bend * 0.6F);
                float half = width / 2.0F * (1.0F - share) * (0.8F + 0.6F * Mth.sin(Mth.PI * share));
                Vector3f left = new Vector3f(side).mul(half).add(middle);
                Vector3f right = new Vector3f(side).mul(-half).add(middle);
                if (lastLeft != null) {
                    this.quad(left, lastLeft, lastRight, right, 0.0F, 1.0F - share, 1.0F, 1.0F - (float) (part - 1) / parts);
                }
                lastLeft = left;
                lastRight = right;
            }
        }
    }

    /**
     * A bent blade with two edges that ends in a tip. It lies flat, facing the viewer.
     *
     * @param from  angle at which it starts
     * @param to    angle of its tip
     * @param out   how much further from the middle the tip is than the start
     */
    void blade(float x, float y, float radius, float out, float from, float to, float width, float thickness, int parts) {
        Vector3f[] last = null;
        for (int part = 0; part <= parts; part++) {
            float share = (float) part / parts;
            float angle = Mth.lerp(share, from, to);
            float half = width / 2.0F * Mth.sqrt(1.0F - share * share) * (0.75F + 0.25F * Mth.sin(share * Mth.PI));
            float middle = radius + out * share;
            float thick = thickness * (1.0F - share * 0.8F);
            Vector3f way = new Vector3f(Mth.cos(angle), Mth.sin(angle), 0.0F);
            Vector3f[] now = {new Vector3f(way).mul(middle + half).add(x, y, 0.0F), new Vector3f(way).mul(middle - half * 0.3F).add(x, y, thick),
                new Vector3f(way).mul(middle - half).add(x, y, 0.0F), new Vector3f(way).mul(middle - half * 0.3F).add(x, y, -thick)};
            if (last != null) {
                float before = (float) (part - 1) / parts;
                for (int side = 0; side < 4; side++) {
                    int next = (side + 1) % 4;
                    boolean outer = side == 0 || side == 3;
                    this.quad(now[side], last[side], last[next], now[next], outer ? side == 0 ? 0.0F : 0.65F : side == 1 ? 0.65F : 1.0F, share, side == 3 ? 0.0F : outer || side == 2 ? 0.65F : 1.0F, before);
                }
            }
            last = now;
        }
    }

    /** A solid ring, or a part of one. The turn moves it out of its flat place. */
    void ring(float x, float y, float z, float radius, float halfWidth, float halfHeight, float from, float to, int parts, Quaternionf turn) {
        for (int part = 0; part < parts; part++) {
            float start = Mth.lerp((float) part / parts, from, to);
            float end = Mth.lerp((float) (part + 1) / parts, from, to);
            Vector3f[] corners = new Vector3f[8];
            for (int corner = 0; corner < 8; corner++) {
                float angle = (corner & 1) == 0 ? start : end;
                float out = radius + ((corner & 2) == 0 ? -halfWidth : halfWidth);
                corners[corner] = turn.transform(new Vector3f(Mth.cos(angle) * out, (corner & 4) == 0 ? -halfHeight : halfHeight, Mth.sin(angle) * out)).add(x, y, z);
            }
            float u0 = (part % 4) / 4.0F;
            float u1 = u0 + 0.25F;
            this.quad(corners[6], corners[2], corners[3], corners[7], u0, 0.0F, u1, 0.3F);
            this.quad(corners[5], corners[1], corners[0], corners[4], u0, 0.0F, u1, 0.3F);
            this.quad(corners[4], corners[6], corners[7], corners[5], u0, 0.0F, u1, 0.3F);
            this.quad(corners[2], corners[0], corners[1], corners[3], u0, 0.0F, u1, 0.3F);
            if (part == 0 && Math.abs(to - from) < Mth.TWO_PI - 0.01F) {
                this.quad(corners[4], corners[0], corners[2], corners[6], 0.0F, 0.0F, 0.3F, 0.3F);
            }
            if (part == parts - 1 && Math.abs(to - from) < Mth.TWO_PI - 0.01F) {
                this.quad(corners[7], corners[3], corners[1], corners[5], 0.0F, 0.0F, 0.3F, 0.3F);
            }
        }
    }
}
