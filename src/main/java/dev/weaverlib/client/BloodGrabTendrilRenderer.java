package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.weaverlib.boss.BloodElemental;
import dev.weaverlib.boss.BloodGrabTendril;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

final class BloodGrabTendrilRenderer extends EntityRenderer<BloodGrabTendril> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "weaverlib", "textures/entity/blood_elemental.png");

    BloodGrabTendrilRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(BloodGrabTendril tether, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int packedLight) {
        BloodElemental boss = tether.boss();
        if (boss == null) return;
        Vec3 start = Vec3.ZERO;
        Vec3 end = boss.position().add(0, 3.0, 0).subtract(tether.position());
        Vec3 side = end.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0e-5) side = end.cross(new Vec3(1, 0, 0));
        side = side.normalize();
        var out = buffers.getBuffer(AngelMesh.layer());
        var matrix = pose.last();
        int strands = 3;
        int steps = 26;
        double time = tether.tickCount + partialTick;
        for (int strand = 0; strand < strands; strand++) {
            Vec3 previousLeft = null, previousRight = null;
            for (int i = 0; i <= steps; i++) {
                double t = i / (double)steps;
                Vec3 center = start.lerp(end, t).add(side.scale(Math.sin(t * Math.PI) * .34 * Math.sin(time * .12 + strand)));
                Vec3 width = side.scale(.035 + .10 * Math.sin(t * Math.PI));
                Vec3 left = center.subtract(width), right = center.add(width);
                if (previousLeft != null) {
                    float alpha = (float)(.48 * (1 - .38 * t));
                    AngelMesh.quad(out, matrix, strand == 0 ? 0xB91E2D : 0x76111D, alpha,
                        alpha, alpha * .9F, alpha * .9F, previousLeft, previousRight, right, left);
                }
                previousLeft = left;
                previousRight = right;
            }
        }
        super.render(tether, yaw, partialTick, pose, buffers, packedLight);
    }

    @Override public ResourceLocation getTextureLocation(BloodGrabTendril entity) { return TEXTURE; }
}
