package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.weaverlib.boss.BloodElemental;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Opaque, volumetric tendrils and restrained attack telegraphs for the Blood Elemental. */
final class BloodTendrilVisual {
    private static final int SIDES = 8;

    private BloodTendrilVisual() {}

    static void render(BloodElemental boss, PoseStack pose, MultiBufferSource buffers, float partialTick) {
        var out = buffers.getBuffer(AngelMesh.wingLayer());
        var matrix = pose.last();
        double time = boss.tickCount + partialTick;
        var target = boss.lashTarget();
        double lashAge = time - boss.lashAnimation();
        boolean lashing = target != null && lashAge >= 0 && lashAge < 10;
        int lashIndex = lashing ? Math.floorMod(target.getId(), BloodElemental.MAX_TENDRILS) : -1;
        double lashProgress = lashing ? Math.sin(lashAge / 9.0 * Math.PI) : 0;

        for (int i = 0; i < boss.tendrils(); i++) {
            double angle = Math.PI * 2.0 * i / BloodElemental.MAX_TENDRILS
                + .13 * Math.sin(time * .028 + i * 1.7);
            Vec3 outward = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 side = new Vec3(-outward.z, 0, outward.x);
            double anchorHeight = 3.15 + .42 * Math.sin(i * 1.37) + .12 * Math.sin(time * .03 + i);
            Vec3 root = outward.scale(.38)
                .add(side.scale(.14 * Math.sin(time * .035 + i * 1.9)))
                .add(0, anchorHeight, 0);
            Vec3 end = outward.scale(5.45 + .24 * Math.sin(time * .025 + i))
                .add(0, .38 + .24 * Math.sin(time * .03 + i * 1.2), 0);
            if (i == lashIndex) {
                Vec3 targetEnd = target.position().subtract(boss.position()).add(0, target.getBbHeight() * .58, 0);
                end = end.lerp(targetEnd, lashProgress);
            }
            List<Vec3> path = new ArrayList<>(19);
            for (int step = 0; step <= 18; step++) {
                double t = step / 18.0;
                double curl = Math.sin(t * Math.PI) * (.25 + .16 * Math.sin(time * .04 + i));
                double droop = Math.sin(t * Math.PI) * (.28 + .10 * Math.cos(time * .025 + i));
                path.add(root.lerp(end, t).add(side.scale(curl)).add(0, -droop, 0));
            }
            // Angular, softly segmented flesh keeps the model's cuboid style without making the limbs rigid.
            renderTube(out, matrix, path, .40, .075, i % 3 == 0 ? 0x85131E : 0x72101B);
        }

        if (boss.bubbleTicks() > 0) renderBubbleCoils(boss, out, matrix, time);
    }

    static void renderGrab(PoseStack pose, MultiBufferSource buffers, Vec3 end, double time) {
        List<Vec3> path = new ArrayList<>(15);
        Vec3 side = end.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0e-5) side = end.cross(new Vec3(1, 0, 0));
        side = side.normalize();
        for (int i = 0; i <= 14; i++) {
            double t = i / 14.0;
            double wave = Math.sin(t * Math.PI * 2 + time * .12) * .22 * Math.sin(t * Math.PI);
            path.add(end.scale(t).add(side.scale(wave)));
        }
        renderTube(buffers.getBuffer(AngelMesh.wingLayer()), pose.last(), path, .30, .13, 0x8D1523);
        renderTube(buffers.getBuffer(AngelMesh.wingLayer()), pose.last(), path, .17, .06, 0xC4323F);
    }

    private static void renderBubbleCoils(BloodElemental boss, com.mojang.blaze3d.vertex.VertexConsumer out,
            PoseStack.Pose matrix, double time) {
        double charge = 1.0 - boss.bubbleTicks() / 40.0;
        double swell = .85 + charge * .8;
        for (int ring = 0; ring < 3; ring++) {
            List<Vec3> loop = new ArrayList<>(33);
            double phase = time * .035 + ring * 2.1;
            double height = 1.45 + ring * 1.55;
            for (int step = 0; step <= 32; step++) {
                double a = Math.PI * 2 * step / 32.0;
                double radius = swell + .13 * Math.sin(a * 3 + phase);
                loop.add(new Vec3(Math.cos(a + phase * .3) * radius, height + .18 * Math.sin(a * 2 + phase),
                    Math.sin(a + phase * .3) * radius));
            }
            renderTube(out, matrix, loop, .10, .10, ring == 1 ? 0xE1474B : 0x9E1829);
        }
    }

    private static void renderTube(com.mojang.blaze3d.vertex.VertexConsumer out, PoseStack.Pose matrix,
            List<Vec3> path, double startRadius, double endRadius, int baseColor) {
        if (path.size() < 2) return;
        Vec3[][] rings = new Vec3[path.size()][SIDES];
        for (int i = 0; i < path.size(); i++) {
            Vec3 before = path.get(Math.max(0, i - 1));
            Vec3 after = path.get(Math.min(path.size() - 1, i + 1));
            Vec3 tangent = after.subtract(before);
            if (tangent.lengthSqr() < 1.0e-8) tangent = new Vec3(0, 1, 0);
            tangent = tangent.normalize();
            Vec3 axisA = tangent.cross(new Vec3(0, 1, 0));
            if (axisA.lengthSqr() < 1.0e-5) axisA = tangent.cross(new Vec3(1, 0, 0));
            axisA = axisA.normalize();
            Vec3 axisB = tangent.cross(axisA).normalize();
            double t = i / (double)(path.size() - 1);
            double radius = Mth.lerp((float)t, (float)startRadius, (float)endRadius);
            // Broad low-amplitude lobes give the flesh a jointed silhouette without sharp block seams.
            radius *= 1.0 + .11 * Math.cos(t * Math.PI * 6.0);
            if (i == path.size() - 1) radius *= .18;
            for (int side = 0; side < SIDES; side++) {
                double a = Math.PI * 2 * side / SIDES;
                double barb = 1.0 + .035 * Math.cos(a * 3 + i * .38);
                rings[i][side] = path.get(i).add(axisA.scale(Math.cos(a) * radius * barb))
                    .add(axisB.scale(Math.sin(a) * radius * barb));
            }
        }
        for (int i = 0; i < path.size() - 1; i++) {
            for (int side = 0; side < SIDES; side++) {
                int next = (side + 1) % SIDES;
                double light = .64 + .32 * Math.max(0, Math.cos((side + .5) * Math.PI * 2 / SIDES - .8));
                double fleshBand = .94 + .06 * Math.cos((i / (double)(path.size() - 1)) * Math.PI * 6.0);
                int color = shade(baseColor, light * fleshBand * (1.0 - .08 * i / (path.size() - 1.0)));
                AngelMesh.quad(out, matrix, color, 1, 1, 1, 1,
                    rings[i][side], rings[i][next], rings[i + 1][next], rings[i + 1][side]);
            }
        }
    }

    private static int shade(int color, double factor) {
        int r = (int)Math.min(255, (color >> 16 & 255) * factor);
        int g = (int)Math.min(255, (color >> 8 & 255) * factor);
        int b = (int)Math.min(255, (color & 255) * factor);
        return r << 16 | g << 8 | b;
    }
}
