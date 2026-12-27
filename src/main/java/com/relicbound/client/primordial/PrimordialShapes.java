package com.relicbound.client.primordial;

import com.relicbound.primordial.PrimordialElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The seven shapes. They stand upright around the middle, about one and a half blocks tall, and move with time, which is given in
 * seconds. Everything solid is drawn first, then everything one can see through.
 */
final class PrimordialShapes {
    /** The body, the glowing matter, the precious part, and the energy one can see through. */
    private static final int BODY = 0;
    private static final int GLOW = 1;
    private static final int GEM = 2;
    private static final int ENERGY = 3;

    private PrimordialShapes() {
    }

    static void draw(PrimordialElement element, Brush brush, boolean solid, float time) {
        switch (element) {
            case EARTH -> earth(brush, solid, time);
            case FIRE -> fire(brush, solid, time);
            case WATER -> water(brush, solid, time);
            case WIND -> wind(brush, solid, time);
            case LIGHTNING -> lightning(brush, solid, time);
            case DARK -> dark(brush, solid, time);
            case LIGHT -> light(brush, solid, time);
        }
    }

    private static Vector3f at(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Quaternionf turn(float x, float y, float z) {
        return new Quaternionf().rotationXYZ(x, y, z);
    }

    private static Vector3f around(float angle, float radius, float y) {
        return at(Mth.cos(angle) * radius, y, Mth.sin(angle) * radius);
    }

    /** A hammer whose head is a piece of mountain that never touches the handle. */
    private static void earth(Brush brush, boolean solid, float time) {
        float hover = Mth.sin(time * 1.4F) * 0.02F;
        float head = 0.42F + hover;
        if (solid) {
            brush.with(BODY, false);
            brush.box(0.0F, -0.36F, 0.0F, 0.045F, 0.44F, 0.045F);
            brush.rock(0.0F, -0.8F, 0.0F, 0.1F, 0.08F, 0.1F, 3, new Quaternionf());
            for (int band = 0; band < 3; band++) {
                brush.with(GLOW, true).box(0.0F, -0.62F + band * 0.22F, 0.0F, 0.055F, 0.016F, 0.055F, turn(0.0F, 0.78F, 0.0F));
            }
            brush.with(BODY, false);
            brush.rock(-0.2F, head, 0.0F, 0.24F, 0.23F, 0.22F, 1, turn(0.0F, 0.2F, 0.35F));
            brush.rock(0.21F, head + 0.02F, 0.02F, 0.22F, 0.21F, 0.2F, 2, turn(0.3F, 0.5F, -0.3F));
            brush.with(GLOW, true).rock(0.0F, head, 0.0F, 0.16F, 0.19F, 0.17F, 5, turn(0.0F, time * 0.2F, 0.0F));
            brush.with(GEM, true);
            brush.crystal(at(-0.06F, head + 0.14F, 0.02F), at(-0.15F, 1.0F, 0.1F), 0.34F, 0.065F, 6);
            brush.crystal(at(0.08F, head + 0.12F, -0.03F), at(0.4F, 1.0F, -0.15F), 0.24F, 0.05F, 6);
            brush.crystal(at(-0.17F, head + 0.12F, -0.04F), at(-0.7F, 1.0F, -0.3F), 0.2F, 0.045F, 6);
            brush.crystal(at(-0.38F, head, 0.0F), at(-1.0F, 0.1F, 0.0F), 0.18F, 0.06F, 6);
            brush.crystal(at(0.37F, head + 0.02F, 0.02F), at(1.0F, -0.1F, 0.1F), 0.16F, 0.055F, 6);
            for (int stone = 0; stone < 6; stone++) {
                float angle = time * 0.6F + stone * Mth.TWO_PI / 6.0F;
                Vector3f spot = around(angle, 0.52F, head - 0.12F + 0.1F * Mth.sin(time * 1.1F + stone * 2.0F));
                float size = 0.035F + 0.014F * (stone % 3);
                brush.with(stone % 3 == 0 ? GEM : BODY, stone % 3 == 0).rock(spot.x, spot.y, spot.z, size, size * 1.2F, size, 10 + stone, turn(time * 0.5F + stone, time * 0.7F, stone));
            }
        } else {
            brush.with(ENERGY, true);
            brush.ring(0.0F, head - 0.06F, 0.0F, 0.46F, 0.012F, 0.012F, 0.0F, Mth.TWO_PI, 28, turn(0.18F * Mth.sin(time * 0.7F), 0.0F, 0.18F * Mth.cos(time * 0.7F)));
            for (int beam = 0; beam < 3; beam++) {
                List<Vector3f> points = new ArrayList<>();
                for (int part = 0; part <= 6; part++) {
                    float share = part / 6.0F;
                    points.add(around(time * 1.6F + beam * 2.09F + share * 3.0F, 0.07F + 0.06F * share, Mth.lerp(share, 0.02F, head - 0.14F)));
                }
                brush.ribbon(points, 0.05F, true);
            }
        }
    }

    /** A great sword of molten rock. Its crust broke, and the fire shows through. */
    private static void fire(Brush brush, boolean solid, float time) {
        if (solid) {
            brush.with(BODY, false);
            brush.box(0.0F, -0.6F, 0.0F, 0.04F, 0.2F, 0.04F);
            brush.rock(0.0F, -0.82F, 0.0F, 0.07F, 0.07F, 0.07F, 4, new Quaternionf());
            brush.crystal(at(-0.05F, -0.36F, 0.0F), at(-1.0F, 0.35F, 0.0F), 0.27F, 0.065F, 5);
            brush.crystal(at(0.05F, -0.36F, 0.0F), at(1.0F, 0.35F, 0.0F), 0.27F, 0.065F, 5);
            brush.rock(0.0F, -0.36F, 0.0F, 0.11F, 0.09F, 0.09F, 6, new Quaternionf());
            brush.with(GEM, true).crystal(at(0.0F, -0.39F, 0.07F), at(0.0F, 0.3F, 1.0F), 0.07F, 0.04F, 6);

            brush.with(GLOW, true);
            brush.box(0.0F, 0.12F, 0.0F, 0.095F, 0.44F, 0.028F);
            brush.crystal(at(0.0F, 0.5F, 0.0F), at(0.0F, 1.0F, 0.0F), 0.34F, 0.1F, 4);
            brush.with(BODY, false);
            for (int plate = 0; plate < 5; plate++) {
                float y = -0.2F + plate * 0.17F;
                float apart = 0.006F * Mth.sin(time * 1.7F + plate);
                brush.box(-0.105F - apart, y, 0.0F, 0.05F, 0.07F, 0.042F, turn(0.0F, 0.0F, 0.22F + 0.05F * (plate % 2)));
                brush.box(0.105F + apart, y + 0.05F, 0.0F, 0.048F, 0.066F, 0.042F, turn(0.0F, 0.0F, -0.24F - 0.05F * (plate % 2)));
                brush.box(0.02F * (plate % 2 == 0 ? 1 : -1), y + 0.02F, 0.0F, 0.035F, 0.045F, 0.04F, turn(0.0F, 0.0F, 0.7F));
            }
            for (int ember = 0; ember < 5; ember++) {
                float rise = (time * 0.35F + ember * 0.2F) % 1.0F;
                float size = 0.018F * (1.0F - rise);
                Vector3f spot = around(ember * 2.4F + time, 0.2F + 0.05F * ember % 0.1F, -0.2F + rise * 1.1F);
                brush.with(GLOW, true).box(spot.x, spot.y, spot.z, size, size, size, turn(time, time * 2.0F, 0.0F));
            }
        } else {
            brush.with(ENERGY, true);
            for (int flame = 0; flame < 7; flame++) {
                float y = -0.24F + flame * 0.12F;
                float side = flame % 2 == 0 ? -1.0F : 1.0F;
                float height = 0.26F + 0.06F * Mth.sin(time * 4.0F + flame * 1.7F);
                brush.flame(at(side * 0.12F, y, 0.0F), at(side * 0.45F, 0.9F, 0.0F), height, 0.13F, time + flame);
            }
            brush.flame(at(0.0F, 0.6F, 0.0F), at(0.0F, 1.0F, 0.0F), 0.36F + 0.04F * Mth.sin(time * 5.0F), 0.2F, time);
        }
    }

    /** A ball of living water, held by arms of old coral. */
    private static void water(Brush brush, boolean solid, float time) {
        float middle = 0.32F + 0.02F * Mth.sin(time * 1.3F);
        if (solid) {
            brush.with(BODY, false);
            brush.box(0.0F, -0.44F, 0.0F, 0.035F, 0.36F, 0.035F);
            brush.box(0.0F, -0.8F, 0.0F, 0.06F, 0.03F, 0.06F, turn(0.0F, 0.78F, 0.0F));
            brush.box(0.0F, -0.1F, 0.0F, 0.075F, 0.04F, 0.075F, turn(0.0F, 0.78F, 0.0F));
            for (int arm = 0; arm < 4; arm++) {
                float angle = arm * Mth.HALF_PI + 0.4F;
                for (int part = 0; part < 6; part++) {
                    float bend = part / 5.0F;
                    float out = 0.06F + 0.29F * Mth.sin(bend * 2.0F);
                    Vector3f spot = around(angle + bend * 0.5F, out, -0.08F + bend * 0.44F);
                    float size = 0.036F * (1.0F - bend * 0.6F);
                    brush.box(spot.x, spot.y, spot.z, size, 0.055F, size, turn(0.0F, -angle, -0.5F + bend));
                }
            }
            brush.with(GEM, true).crystal(at(0.0F, middle - 0.09F, 0.0F), at(0.0F, 1.0F, 0.0F), 0.18F, 0.06F, 6);
            for (int drop = 0; drop < 7; drop++) {
                float angle = -time * 0.9F + drop * Mth.TWO_PI / 7.0F;
                Vector3f spot = around(angle, 0.42F + 0.03F * Mth.sin(time + drop), middle + 0.16F * Mth.sin(time * 1.2F + drop * 1.9F));
                float size = 0.02F + 0.009F * (drop % 3);
                brush.with(GLOW, true).ball(spot.x, spot.y, spot.z, size, 0.12F, time * 2.0F + drop);
            }
        } else {
            for (int band = 0; band < 3; band++) {
                List<Vector3f> points = new ArrayList<>();
                Quaternionf tilt = turn(0.5F + band * 1.05F, band * 2.0F, 0.0F);
                for (int part = 0; part <= 16; part++) {
                    float share = part / 16.0F;
                    Vector3f spot = around(time * (1.5F + 0.2F * band) + share * 4.4F, 0.34F + 0.02F * Mth.sin(share * 12.0F + time * 3.0F), 0.0F);
                    points.add(tilt.transform(spot).add(0.0F, middle, 0.0F));
                }
                brush.with(ENERGY, true).ribbon(points, 0.075F, true);
            }
            brush.with(ENERGY, false).alpha(0.75F).ball(0.0F, middle, 0.0F, 0.24F, 0.055F, time);
        }
    }

    /** A wheel of feathers and blades around a grip. It never stops turning. */
    private static void wind(Brush brush, boolean solid, float time) {
        float spin = time * 1.8F;
        if (solid) {
            brush.with(BODY, false);
            brush.box(0.0F, 0.0F, 0.0F, 0.035F, 0.24F, 0.035F);
            brush.box(0.0F, 0.0F, 0.0F, 0.045F, 0.09F, 0.045F, turn(0.0F, 0.78F, 0.0F));
            brush.ring(0.0F, 0.0F, 0.0F, 0.27F, 0.022F, 0.024F, 0.0F, Mth.TWO_PI, 24, turn(Mth.HALF_PI, 0.0F, 0.0F));
            for (int blade = 0; blade < 6; blade++) {
                float angle = -spin + blade * Mth.TWO_PI / 6.0F;
                brush.with(BODY, false).blade(0.0F, 0.0F, 0.33F, 0.36F, angle, angle + 0.95F, 0.2F, 0.028F, 8);
                brush.with(GEM, true).blade(0.0F, 0.0F, 0.43F, 0.29F, angle + 0.02F, angle + 1.0F, 0.04F, 0.034F, 8);
                brush.with(GEM, true).crystal(at(Mth.cos(angle) * 0.3F, Mth.sin(angle) * 0.3F, 0.0F), at(Mth.cos(angle), Mth.sin(angle), 0.0F), 0.1F, 0.025F, 4);
            }
        } else {
            for (int swirl = 0; swirl < 5; swirl++) {
                List<Vector3f> points = new ArrayList<>();
                float radius = 0.4F + 0.085F * swirl;
                for (int part = 0; part <= 14; part++) {
                    float angle = time * (3.2F - 0.35F * swirl) + swirl * 1.7F + part / 14.0F * 2.6F;
                    points.add(at(Mth.cos(angle) * radius, Mth.sin(angle) * radius, 0.09F * Mth.sin(angle * 2.0F + time + swirl)));
                }
                brush.with(ENERGY, true).ribbon(points, 0.06F, true);
            }
        }
    }

    private static final float[][] BOLT = {{0.0F, -0.82F}, {0.09F, -0.52F}, {-0.07F, -0.3F}, {0.07F, 0.0F}, {-0.1F, 0.2F}, {0.05F, 0.46F}, {0.0F, 0.86F}};

    /** A bolt that broke when it hit the ground. Its splinters still remember their shape. */
    private static void lightning(Brush brush, boolean solid, float time) {
        // It jumps from one moment to the next.
        int moment = (int) (time * 14.0F);
        RandomSource random = RandomSource.create(moment * 7919L);
        if (solid) {
            for (int part = 0; part + 1 < BOLT.length; part++) {
                float shake = 0.008F * Mth.sin(time * 9.0F + part * 2.0F);
                Vector3f from = at(BOLT[part][0] + shake, BOLT[part][1], 0.0F);
                Vector3f to = at(BOLT[part + 1][0] + shake, BOLT[part + 1][1], 0.0F);
                Vector3f way = new Vector3f(to).sub(from);
                boolean last = part == BOLT.length - 2;
                brush.with(part == 1 || part == 2 ? BODY : GLOW, part != 1 && part != 2)
                    .crystal(new Vector3f(way).mul(0.1F).add(from), way, way.length() * (last ? 1.1F : 0.86F), last ? 0.085F : part == 1 || part == 2 ? 0.05F : 0.06F, 4);
            }
            brush.with(BODY, false);
            brush.crystal(at(-0.06F, 0.4F, 0.0F), at(-1.0F, 0.9F, 0.0F), 0.24F, 0.05F, 4);
            brush.crystal(at(0.12F, 0.5F, 0.0F), at(1.0F, 1.1F, 0.0F), 0.22F, 0.045F, 4);
            for (int piece = 0; piece < 7; piece++) {
                float angle = time * 0.8F + piece * 0.9F;
                Vector3f spot = around(angle, 0.19F + 0.02F * piece, -0.35F + piece * 0.17F);
                brush.with(piece % 2 == 0 ? GEM : BODY, piece % 2 == 0).crystal(spot, at(0.3F, 1.0F, 0.2F * piece), 0.075F, 0.018F, 4);
            }
        } else {
            brush.with(ENERGY, true);
            for (int arc = 0; arc < 5; arc++) {
                int start = random.nextInt(BOLT.length - 2);
                List<Vector3f> points = new ArrayList<>();
                for (int part = 0; part <= 5; part++) {
                    float share = part / 5.0F * 2.0F;
                    int index = Math.min(start + (int) share, BOLT.length - 2);
                    float within = Math.min(1.0F, start + share - index);
                    float wild = part == 0 || part == 5 ? 0.02F : 0.13F;
                    points.add(at(Mth.lerp(within, BOLT[index][0], BOLT[index + 1][0]) + (random.nextFloat() - 0.5F) * 2.0F * wild,
                        Mth.lerp(within, BOLT[index][1], BOLT[index + 1][1]), (random.nextFloat() - 0.5F) * 2.0F * wild));
                }
                brush.ribbon(points, 0.028F, false);
            }
        }
    }

    /** A scythe around an eye that never closes. The eye looks about. */
    private static void dark(Brush brush, boolean solid, float time) {
        float middle = 0.45F;
        float lookX = 0.5F * Mth.sin(time * 0.7F) + 0.25F * Mth.sin(time * 2.3F);
        float lookY = 0.3F * Mth.sin(time * 0.9F + 1.0F);
        if (solid) {
            brush.with(BODY, false);
            brush.box(0.0F, -0.26F, 0.0F, 0.032F, 0.56F, 0.032F);
            brush.crystal(at(0.0F, -0.8F, 0.0F), at(0.0F, -1.0F, 0.0F), 0.12F, 0.045F, 4);
            for (int band = 0; band < 3; band++) {
                brush.with(GEM, true).box(0.0F, -0.6F + band * 0.24F, 0.0F, 0.04F, 0.013F, 0.04F, turn(0.0F, 0.78F, 0.0F));
            }
            // The blade grows out of the end of the staff and bends around the eye.
            brush.with(BODY, false).blade(0.0F, 0.13F, 0.56F, 0.14F, 1.25F, 3.45F, 0.26F, 0.035F, 14);
            brush.with(GLOW, true).blade(0.0F, 0.13F, 0.445F, 0.225F, 1.3F, 3.42F, 0.045F, 0.03F, 14);
            brush.with(BODY, false).blade(0.0F, 0.13F, 0.56F, 0.12F, 1.35F, 0.55F, 0.2F, 0.03F, 6);
            brush.with(GEM, true).crystal(at(0.02F, 0.72F, 0.0F), at(0.1F, 1.0F, 0.0F), 0.17F, 0.04F, 4);
            brush.with(BODY, false).ring(0.0F, middle, 0.0F, 0.18F, 0.024F, 0.03F, 0.0F, Mth.TWO_PI, 20, turn(Mth.HALF_PI, 0.0F, 0.0F));
            brush.with(BODY, false).ball(0.0F, middle, 0.0F, 0.115F, 0.0F, time);
            for (int side = -1; side <= 1; side += 2) {
                Vector3f iris = turn(lookY, lookX, 0.0F).transform(at(0.0F, 0.0F, side * 0.1F));
                brush.with(GEM, true).ball(iris.x, middle + iris.y, iris.z, 0.048F, 0.0F, time);
                Vector3f pupil = turn(lookY, lookX, 0.0F).transform(at(0.0F, 0.0F, side * 0.14F));
                brush.with(BODY, false).box(pupil.x, middle + pupil.y, pupil.z, 0.008F, 0.03F, 0.01F, turn(lookY, lookX, 0.0F));
            }
        } else {
            brush.with(ENERGY, true);
            for (int wisp = 0; wisp < 7; wisp++) {
                List<Vector3f> points = new ArrayList<>();
                float foot = wisp * 0.9F;
                for (int part = 0; part <= 8; part++) {
                    float share = part / 8.0F;
                    float fall = middle + 0.12F - share * (0.5F + 0.12F * Mth.sin(time + wisp));
                    points.add(around(foot + time * 0.5F + share * 1.6F, 0.15F + 0.06F * share + 0.03F * Mth.sin(time * 2.0F + share * 6.0F + wisp), fall));
                }
                brush.ribbon(points, 0.07F, true);
            }
        }
    }

    /** A staff that carries a small sun: a white crystal inside a golden ring. */
    private static void light(Brush brush, boolean solid, float time) {
        float middle = 0.42F + 0.015F * Mth.sin(time * 1.2F);
        if (solid) {
            brush.with(BODY, false);
            brush.box(0.0F, -0.4F, 0.0F, 0.03F, 0.42F, 0.03F);
            brush.box(0.0F, -0.82F, 0.0F, 0.05F, 0.035F, 0.05F, turn(0.0F, 0.78F, 0.0F));
            brush.box(0.0F, -0.45F, 0.0F, 0.042F, 0.03F, 0.042F, turn(0.0F, 0.78F, 0.0F));
            brush.box(0.0F, 0.02F, 0.0F, 0.06F, 0.03F, 0.06F, turn(0.0F, 0.78F, 0.0F));
            brush.ring(0.0F, 0.42F, 0.0F, 0.33F, 0.026F, 0.026F, -Mth.HALF_PI + 0.55F + Mth.PI, -Mth.HALF_PI - 0.55F + 3.0F * Mth.PI, 26, turn(-Mth.HALF_PI, 0.0F, 0.0F));
            brush.crystal(at(-0.05F, 0.05F, 0.0F), at(-0.9F, 0.55F, 0.0F), 0.2F, 0.035F, 4);
            brush.crystal(at(0.05F, 0.05F, 0.0F), at(0.9F, 0.55F, 0.0F), 0.2F, 0.035F, 4);
            for (int ray = 0; ray < 7; ray++) {
                float angle = Mth.HALF_PI + (ray - 3) * 0.52F;
                float size = ray == 3 ? 0.21F : ray % 2 == 1 ? 0.15F : 0.1F;
                brush.crystal(at(Mth.cos(angle) * 0.35F, 0.42F + Mth.sin(angle) * 0.35F, 0.0F), at(Mth.cos(angle), Mth.sin(angle), 0.0F), size, 0.028F, 4);
            }
            brush.with(GEM, true);
            Quaternionf spin = turn(0.0F, time * 0.8F, 0.0F);
            brush.crystal(at(0.0F, middle, 0.0F), at(0.0F, 1.0F, 0.0F), 0.23F, 0.085F, 6);
            brush.crystal(at(0.0F, middle, 0.0F), at(0.0F, -1.0F, 0.0F), 0.23F, 0.085F, 6);
            for (int shard = 0; shard < 4; shard++) {
                Vector3f spot = spin.transform(around(shard * Mth.HALF_PI, 0.19F, 0.0F));
                brush.with(shard % 2 == 0 ? GEM : GLOW, true).crystal(at(spot.x, middle - 0.03F + 0.05F * Mth.sin(time * 1.6F + shard * 1.5F), spot.z), at(0.0F, 1.0F, 0.0F), 0.09F, 0.022F, 4);
            }
        } else {
            brush.with(ENERGY, true);
            for (int beam = 0; beam < 8; beam++) {
                float angle = beam * Mth.TWO_PI / 8.0F + time * 0.25F;
                float length = 0.23F + 0.05F * Mth.sin(time * 2.0F + beam * 2.4F);
                List<Vector3f> points = List.of(at(Mth.cos(angle) * 0.06F, middle + Mth.sin(angle) * 0.06F, 0.0F),
                    at(Mth.cos(angle) * length * 0.6F, middle + Mth.sin(angle) * length * 0.6F, 0.0F), at(Mth.cos(angle) * length, middle + Mth.sin(angle) * length, 0.0F));
                brush.alpha(0.7F).ribbon(points, 0.05F, true);
            }
            brush.alpha(1.0F).ring(0.0F, middle, 0.0F, 0.25F, 0.008F, 0.008F, 0.0F, Mth.TWO_PI, 24, turn(0.35F + 0.1F * Mth.sin(time), time * 0.6F, 0.0F));
        }
    }
}
