package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.weaverlib.boss.BloodElemental;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Continuous, low-frequency mesh haze and a restrained screen tint; no native particles. */
final class BloodMistVisual {
    private BloodMistVisual() {}

    static void render(BloodElemental boss, PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers,
            int packedLight, float partialTick) {
        float radius = boss.mistRadius();
        if (radius < 1) return;
        pose.pushPose();
        pose.translate(0, 3.0, 0);
        var out = buffers.getBuffer(AngelMesh.layer());
        var matrix = pose.last();
        double time = boss.level().getGameTime() + partialTick;
        int latitudes = 11, longitudes = 28;
        double[] scales = {.48, .74, 1.0};
        for (int shell = 0; shell < scales.length; shell++) {
            double scale = scales[shell];
            for (int lat = 0; lat < latitudes; lat++) {
                double phi0 = Math.PI * lat / latitudes;
                double phi1 = Math.PI * (lat + 1) / latitudes;
                for (int lon = 0; lon < longitudes; lon++) {
                    double rotation = shell == 1 ? -.004 : .006;
                    double theta0 = Math.TAU * lon / longitudes + time * rotation;
                    double theta1 = Math.TAU * (lon + 1) / longitudes + time * rotation;
                    Vec3 a = point(radius * scale, phi0, theta0, time);
                    Vec3 b = point(radius * scale, phi0, theta1, time);
                    Vec3 c = point(radius * scale, phi1, theta1, time);
                    Vec3 d = point(radius * scale, phi1, theta0, time);
                    float alpha = shell == 0 ? .075F : shell == 1 ? .10F : .055F;
                    int color = shell == 1 ? 0x72101D : 0xA31525;
                    AngelMesh.quad(out, matrix, color,
                        alpha, alpha, alpha, alpha, a, b, c, d);
                }
            }
        }
        pose.popPose();
    }

    private static Vec3 point(double radius, double phi, double theta, double time) {
        double wave = 1 + .025 * Math.sin(theta * 5 + phi * 7 + time * .045);
        double r = radius * wave;
        return new Vec3(Math.sin(phi) * Math.cos(theta) * r,
            Math.cos(phi) * r * .68,
            Math.sin(phi) * Math.sin(theta) * r);
    }

    static void overlay(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var level = minecraft.level;
        if (player == null || level == null || minecraft.options.hideGui || player.isSpectator()) return;
        float maxAlpha = 0;
        for (BloodElemental boss : level.getEntitiesOfClass(BloodElemental.class,
                player.getBoundingBox().inflate(32), BloodElemental::isAlive)) {
            double radius = boss.mistRadius();
            double distance = Math.sqrt(player.distanceToSqr(boss));
            if (radius > 0 && distance < radius) {
                maxAlpha = Math.max(maxAlpha, .13F + .12F * (float)(1.0 - distance / radius));
            }
        }
        if (maxAlpha <= 0) return;
        int color = (Math.round(maxAlpha * 255) << 24) | 0x35080E;
        event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), color);
    }
}
