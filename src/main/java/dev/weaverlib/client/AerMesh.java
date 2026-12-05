package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;

/** Layered, subdivided wind surfaces. The meshes use fluid shapes rather than feather or wing silhouettes. */
final class AerMesh {
    private static final int BODY = 0x82B8CF;
    private static final int EDGE = 0xC8E5EC;
    private static final int CORE = 0xE1F2F2;
    private AerMesh() {}

    static RenderType surfaceLayer() { return Surface.TYPE; }
    static RenderType detailLayer() { return Detail.TYPE; }

    private static final class Surface extends RenderType {
        private static final RenderType TYPE = create("weaverlib_aer_surface", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, true, CompositeState.builder()
                .setShaderState(POSITION_COLOR_SHADER).setCullState(NO_CULL)
                .setDepthTestState(LEQUAL_DEPTH_TEST).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setWriteMaskState(COLOR_DEPTH_WRITE).createCompositeState(false));
        private Surface() { super("weaverlib_aer_surface", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, true, () -> {}, () -> {}); }
    }
    private static final class Detail extends RenderType {
        private static final RenderType TYPE = create("weaverlib_aer_detail", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, true, CompositeState.builder()
                .setShaderState(POSITION_COLOR_SHADER).setCullState(NO_CULL)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        private Detail() { super("weaverlib_aer_detail", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, true, () -> {}, () -> {}); }
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, int color,
            double a, double b, double c, double d, Vec3 p, Vec3 q, Vec3 r, Vec3 s) {
        vertex(out, pose, color, a, p); vertex(out, pose, color, b, q);
        vertex(out, pose, color, c, r); vertex(out, pose, color, d, s);
    }
    private static void vertex(VertexConsumer out, PoseStack.Pose pose, int color, double alpha, Vec3 point) {
        out.addVertex(pose, (float)point.x, (float)point.y, (float)point.z)
            .setColor((int)(color >> 16 & 255), (int)(color >> 8 & 255), (int)(color & 255),
                (int)Math.round(Math.clamp(alpha, 0, 1) * 255));
    }
    private static Vec3 mix(Vec3 a, Vec3 b, double t) { return a.add(b.subtract(a).scale(t)); }
    /** A traveling crescent with a broad translucent body, tapered edges, and fine internal channels. */
    static void blade(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, Vec3 direction, Vec3 axis, double width, double alpha) {
        direction = direction.normalize(); axis = axis.normalize();
        Vec3 across = direction.cross(axis).normalize();
        int segments = 30;
        Vec3[] left = new Vec3[segments + 1], right = new Vec3[segments + 1];
        for (int i = 0; i <= segments; i++) {
            double t = i / (double)segments, shape = Math.pow(Math.sin(Math.PI * t), .72);
            Vec3 spine = center.add(axis.scale((t - .5) * width))
                .add(direction.scale(.16 * Math.sin(Math.PI * t)));
            double half = (.025 + .22 * shape) * Math.min(1, width / 1.6);
            left[i] = spine.subtract(across.scale(half)); right[i] = spine.add(across.scale(half));
        }
        for (int i = 0; i < segments; i++) {
            double t = (i + .5) / segments, shape = Math.pow(Math.sin(Math.PI * t), .72);
            quad(surface, pose, BODY, alpha * (.12 + .14 * shape), alpha * (.14 + .14 * shape),
                alpha * (.10 + .12 * shape), alpha * (.10 + .12 * shape),
                left[i], right[i], right[i + 1], left[i + 1]);
            Vec3 midA = mix(left[i], right[i], .5), midB = mix(left[i + 1], right[i + 1], .5);
            quad(detail, pose, EDGE, 0, alpha * .30 * shape, alpha * .30 * shape, 0,
                left[i], midA, midB, left[i + 1]);
            quad(detail, pose, CORE, alpha * .12 * shape, alpha * .12 * shape,
                alpha * .12 * shape, alpha * .12 * shape,
                mix(left[i], right[i], .46), mix(left[i], right[i], .54),
                mix(left[i + 1], right[i + 1], .54), mix(left[i + 1], right[i + 1], .46));
        }
        // Broken, gently curved edge tracers make the blade legible without a hard white outline.
        for (int rail = 0; rail < 2; rail++) {
            Vec3 previous = rail == 0 ? left[0] : right[0];
            for (int i = 1; i <= segments; i++) {
                Vec3 next = rail == 0 ? left[i] : right[i];
                if (i % 5 != 0) quad(detail, pose, EDGE, alpha * .20, alpha * .20, alpha * .20, alpha * .20,
                    previous, previous.add(across.scale(.018)), next.add(across.scale(.018)), next);
                previous = next;
            }
        }
    }

    /** Expanding cone shell with a rolled leading edge and broad longitudinal flow panels. */
    static void cone(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 origin, Vec3 direction, Vec3 side, double length, double progress, double alpha) {
        direction = direction.normalize(); side = side.normalize();
        Vec3 up = direction.cross(side).normalize();
        double front = length * progress, maxRadius = Math.max(.08, front * .48);
        int rings = 12, around = 64;
        for (int r = 0; r < rings; r++) {
            double ta = r / (double)rings, tb = (r + 1) / (double)rings;
            for (int i = 0; i < around; i++) {
                double a = Math.TAU * i / around, b = Math.TAU * (i + 1) / around;
                Vec3 p = conePoint(origin, direction, side, up, front, maxRadius, ta, a);
                Vec3 q = conePoint(origin, direction, side, up, front, maxRadius, ta, b);
                Vec3 s = conePoint(origin, direction, side, up, front, maxRadius, tb, a);
                Vec3 t = conePoint(origin, direction, side, up, front, maxRadius, tb, b);
                double shade = .70 + .30 * Math.sin(a * 8 + ta * 3);
                quad(surface, pose, BODY, alpha * .07 * shade, alpha * .07 * shade,
                    alpha * .07 * shade, alpha * .07 * shade, p, q, t, s);
                if (r % 2 == 0 && i % 4 == 0)
                    quad(detail, pose, EDGE, alpha * .10, alpha * .10, alpha * .10, alpha * .10,
                        p, q, t, s);
            }
        }
        // Subtle helical currents run through the volume instead of forming a bare wire cone.
        for (int strand = 0; strand < 10; strand++) {
            int steps = 36;
            for (int i = 0; i < steps; i++) {
                double ta = i / (double)steps, tb = (i + 1) / (double)steps;
                double aa = strand * Math.TAU / 10 + ta * Math.PI * 1.4;
                double ab = strand * Math.TAU / 10 + tb * Math.PI * 1.4;
                Vec3 p = conePoint(origin, direction, side, up, front, maxRadius * .93, ta, aa);
                Vec3 q = conePoint(origin, direction, side, up, front, maxRadius * .93, tb, ab);
                Vec3 radial = side.scale(Math.cos(aa)).add(up.scale(Math.sin(aa))).normalize();
                Vec3 radial2 = side.scale(Math.cos(ab)).add(up.scale(Math.sin(ab))).normalize();
                quad(detail, pose, strand % 3 == 0 ? CORE : EDGE, alpha * .14, alpha * .14,
                    alpha * .08, alpha * .08, p.subtract(radial.scale(.018)),
                    p.add(radial.scale(.018)), q.add(radial2.scale(.018)), q.subtract(radial2.scale(.018)));
            }
        }
        ring(surface, detail, pose, origin.add(direction.scale(front)), direction, side, up,
            maxRadius, .12, alpha * .30);
    }

    private static Vec3 conePoint(Vec3 origin, Vec3 direction, Vec3 side, Vec3 up,
            double front, double radius, double t, double angle) {
        double wobble = 1 + .035 * Math.sin(angle * 5 - t * 7);
        double r = Math.max(.012, radius * t * wobble);
        return origin.add(direction.scale(front * t)).add(side.scale(Math.cos(angle) * r))
            .add(up.scale(Math.sin(angle) * r));
    }

    /** A set of broad, inward-curling currents defines the three-dimensional vacuum field. */
    static void vortex(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, double radius, double age, double alpha) {
        for (int strand = 0; strand < 9; strand++) {
            int steps = 42;
            for (int i = 0; i < steps; i++) {
                double ta = i / (double)steps, tb = (i + 1) / (double)steps;
                Vec3[] a = vortexSection(center, radius, age, strand, ta);
                Vec3[] b = vortexSection(center, radius, age, strand, tb);
                double fade = Math.pow(Math.sin(Math.PI * (ta + tb) * .5), .45);
                quad(surface, pose, BODY, alpha * .075 * fade, alpha * .09 * fade,
                    alpha * .085 * fade, alpha * .06 * fade, a[0], a[1], b[1], b[0]);
                Vec3 midA = mix(a[0], a[1], .5), midB = mix(b[0], b[1], .5);
                quad(detail, pose, strand % 3 == 0 ? CORE : EDGE,
                    alpha * .16 * fade, alpha * .10 * fade, alpha * .08 * fade, alpha * .14 * fade,
                    a[0], midA, midB, b[0]);
            }
        }
        Vec3 up = new Vec3(0, 1, 0), side = new Vec3(1, 0, 0), front = new Vec3(0, 0, 1);
        for (int i = 0; i < 4; i++) {
            double y = (i - 1.5) * .58;
            ring(surface, detail, pose, center.add(0, y, 0), up, side, front,
                radius * (.62 + .035 * Math.sin(age * .025 + i)), .10, alpha * .15);
        }
    }

    private static Vec3[] vortexSection(Vec3 center, double radius, double age, int strand, double t) {
        double phase = strand * Math.TAU / 9 + t * Math.TAU * 1.35 + age * .006;
        double radial = radius * (.88 - .70 * t);
        double y = (t - .5) * 3.1 + .26 * Math.sin(phase * 1.2);
        Vec3 outward = new Vec3(Math.cos(phase), .12 * Math.cos(phase * 1.2), Math.sin(phase)).normalize();
        Vec3 p = center.add(Math.cos(phase) * radial, y, Math.sin(phase) * radial);
        double half = (.045 + .16 * Math.sin(Math.PI * t));
        return new Vec3[]{p.subtract(outward.scale(half)), p.add(outward.scale(half))};
    }

    /** A continuous, low-opacity pressure membrane with curved seams and subtle panel shading. */
    static void bubble(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, double age, double alpha) {
        int latitudes = 20, longitudes = 64;
        for (int y = 0; y < latitudes; y++) {
            double p0 = Math.PI * y / latitudes, p1 = Math.PI * (y + 1) / latitudes;
            for (int x = 0; x < longitudes; x++) {
                double a0 = Math.TAU * x / longitudes, a1 = Math.TAU * (x + 1) / longitudes;
                Vec3 p = bubblePoint(center, p0, a0), q = bubblePoint(center, p0, a1);
                Vec3 r = bubblePoint(center, p1, a1), s = bubblePoint(center, p1, a0);
                double panel = .82 + .18 * Math.sin(a0 * 8 + p0 * 6);
                quad(surface, pose, BODY, alpha * .075 * panel, alpha * .075 * panel,
                    alpha * .075 * panel, alpha * .075 * panel, p, q, r, s);
                if ((y % 2 == 0 && x % 4 == 0) || (x % 16 == 0 && y % 3 == 0))
                    quad(detail, pose, EDGE, alpha * .16, alpha * .16, alpha * .16, alpha * .16,
                        p, q, r, s);
            }
        }
        // Fine curved current lines glide around the shield at a deliberately slow rate.
        for (int meridian = 0; meridian < 8; meridian++) {
            double phi = meridian * Math.TAU / 8 + age * .0015;
            Vec3 prev = bubblePoint(center, .04, phi);
            for (int i = 1; i <= 28; i++) {
                double polar = .04 + (Math.PI - .08) * i / 28;
                Vec3 next = bubblePoint(center, polar, phi + .08 * Math.sin(polar * 3 + age * .004));
                ribbon(detail, pose, prev, next, new Vec3(0, 0, 1), .012, CORE, alpha * .18);
                prev = next;
            }
        }
        for (int latitude = 1; latitude <= 5; latitude++) {
            double polar = Math.PI * latitude / 6;
            for (int i = 0; i < longitudes; i++) {
                double a = Math.TAU * i / longitudes, b = Math.TAU * (i + 1) / longitudes;
                Vec3 p = bubblePoint(center, polar, a), q = bubblePoint(center, polar, b);
                ribbon(detail, pose, p, q, new Vec3(0, 1, 0), .01, EDGE, alpha * .15);
            }
        }
    }

    private static Vec3 bubblePoint(Vec3 center, double polar, double angle) {
        double r = 1 + .012 * Math.sin(angle * 5 + polar * 8);
        return center.add(Math.sin(polar) * Math.cos(angle) * .88 * r,
            Math.cos(polar) * 1.18 * r, Math.sin(polar) * Math.sin(angle) * .88 * r);
    }

    /** Parallel semi-transparent sheets skim the ground and curl softly behind the gliding player. */
    static void current(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, Vec3 direction, double age, double alpha) {
        Vec3 forward = direction.multiply(1, 0, 1).normalize();
        if (forward.lengthSqr() < .01) forward = new Vec3(0, 0, 1);
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        for (int lane = -2; lane <= 2; lane++) {
            int steps = 26;
            Vec3 left = null, right = null;
            for (int i = 0; i <= steps; i++) {
                double t = i / (double)steps;
                double spread = (lane * .28) + Math.sin(t * Math.PI * 2 + age * .018 + lane) * .08;
                double y = -.72 + Math.sin(t * Math.PI * 2 + age * .02 + lane * .6) * .045;
                Vec3 point = center.add(forward.scale(-t * 2.2)).add(side.scale(spread)).add(0, y, 0);
                double half = .035 + .12 * Math.sin(Math.PI * t);
                Vec3 l = point.subtract(side.scale(half)), r = point.add(side.scale(half));
                if (left != null) {
                    double fade = .72 - Math.abs(lane) * .11;
                    quad(surface, pose, BODY, alpha * .11 * fade, alpha * .12 * fade,
                        alpha * .10 * fade, alpha * .10 * fade, left, right, r, l);
                    if (i % 2 == 0) ribbon(detail, pose, mix(l, r, .52), mix(l, r, .52).add(forward.scale(.13)),
                        side, .012, EDGE, alpha * .16 * fade);
                }
                left = l; right = r;
            }
            if (left != null && right != null)
                ribbon(detail, pose, left, right, new Vec3(0, 1, 0), .012, EDGE, alpha * .18);
        }
    }

    /** Broad helical sheets wrap the player in a slow rising air current during powered flight. */
    static void spiral(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, double age, double alpha) {
        for (int lane = 0; lane < 4; lane++) {
            int steps = 48;
            Vec3 prevA = null, prevB = null;
            for (int i = 0; i <= steps; i++) {
                double t = i / (double)steps;
                double angle = t * Math.TAU * 1.35 + lane * Math.TAU / 4 + age * .003;
                double radius = .47 + .08 * Math.sin(t * Math.PI);
                Vec3 a = helixPoint(center, radius, angle - .15, t);
                Vec3 b = helixPoint(center, radius, angle + .15, t);
                if (prevA != null) {
                    double alphaFactor = .75 + .25 * Math.sin(t * Math.PI);
                    quad(surface, pose, BODY, alpha * .10 * alphaFactor, alpha * .12 * alphaFactor,
                        alpha * .12 * alphaFactor, alpha * .09 * alphaFactor, prevA, prevB, b, a);
                    ribbon(detail, pose, mix(a, b, .5), mix(prevA, prevB, .5),
                        new Vec3(Math.cos(angle), 0, Math.sin(angle)), .018, EDGE, alpha * .20);
                    if (i % 4 == 0)
                        ribbon(detail, pose, a, b, new Vec3(0, 1, 0), .012, CORE, alpha * .16);
                }
                prevA = a; prevB = b;
            }
        }
    }

    private static Vec3 helixPoint(Vec3 center, double radius, double angle, double t) {
        return center.add(Math.cos(angle) * radius, -1.0 + 2.0 * t, Math.sin(angle) * radius);
    }

    /** Expanding annular pressure surfaces with three soft, uneven concentric ridges. */
    static void burst(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, double radius, double progress, double alpha) {
        for (int ring = 0; ring < 3; ring++) {
            double base = radius * (1 + ring * .17), thickness = .10 + ring * .018;
            int steps = 64;
            for (int i = 0; i < steps; i++) {
                double a = i * Math.TAU / steps, b = (i + 1) * Math.TAU / steps;
                double wobbleA = 1 + .045 * Math.sin(a * 7 + ring), wobbleB = 1 + .045 * Math.sin(b * 7 + ring);
                Vec3 p = center.add(Math.cos(a) * base * wobbleA, Math.sin(a * 3 + progress * 2) * .06,
                    Math.sin(a) * base * wobbleA);
                Vec3 q = center.add(Math.cos(b) * base * wobbleB, Math.sin(b * 3 + progress * 2) * .06,
                    Math.sin(b) * base * wobbleB);
                Vec3 r = center.add(Math.cos(b) * (base + thickness) * wobbleB, Math.sin(b * 3 + progress * 2) * .06,
                    Math.sin(b) * (base + thickness) * wobbleB);
                Vec3 s = center.add(Math.cos(a) * (base + thickness) * wobbleA, Math.sin(a * 3 + progress * 2) * .06,
                    Math.sin(a) * (base + thickness) * wobbleA);
                quad(surface, pose, BODY, alpha * .10, alpha * .12, alpha * .09, alpha * .10, p, q, r, s);
                quad(detail, pose, ring == 1 ? CORE : EDGE, alpha * .20, alpha * .20,
                    alpha * .20, alpha * .20, p, q, q.add(0, .018, 0), p.add(0, .018, 0));
            }
        }
    }

    private static void ring(VertexConsumer surface, VertexConsumer detail, PoseStack.Pose pose,
            Vec3 center, Vec3 normal, Vec3 side, Vec3 up, double radius, double thickness, double alpha) {
        normal = normal.normalize(); side = side.normalize(); up = up.normalize();
        int steps = 64;
        for (int i = 0; i < steps; i++) {
            double a = i * Math.TAU / steps, b = (i + 1) * Math.TAU / steps;
            Vec3 p = center.add(side.scale(Math.cos(a) * radius)).add(up.scale(Math.sin(a) * radius));
            Vec3 q = center.add(side.scale(Math.cos(b) * radius)).add(up.scale(Math.sin(b) * radius));
            Vec3 r = center.add(side.scale(Math.cos(b) * (radius + thickness))).add(up.scale(Math.sin(b) * (radius + thickness)));
            Vec3 s = center.add(side.scale(Math.cos(a) * (radius + thickness))).add(up.scale(Math.sin(a) * (radius + thickness)));
            quad(surface, pose, BODY, alpha * .12, alpha * .15, alpha * .12, alpha * .10, p, q, r, s);
            quad(detail, pose, EDGE, alpha * .22, alpha * .22, alpha * .16, alpha * .16, p, q, q.add(normal.scale(.018)), p.add(normal.scale(.018)));
        }
    }

    private static void ribbon(VertexConsumer out, PoseStack.Pose pose, Vec3 a, Vec3 b,
            Vec3 side, double width, int color, double alpha) {
        side = side.normalize().scale(width * .5);
        quad(out, pose, color, alpha, alpha, alpha * .72, alpha * .72,
            a.subtract(side), a.add(side), b.add(side), b.subtract(side));
    }
}
