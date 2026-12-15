package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.weaverlib.boss.BloodElemental;
import dev.weaverlib.boss.BloodGrabTendril;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

final class BloodGrabTendrilRenderer extends EntityRenderer<BloodGrabTendril> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "weaverlib", "textures/entity/blood_elemental.png");

    BloodGrabTendrilRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(BloodGrabTendril tether, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int packedLight) {
        BloodElemental boss = tether.boss();
        if (boss == null) return;
        var end = boss.position().add(0, 3.0, 0).subtract(tether.position());
        BloodTendrilVisual.renderGrab(pose, buffers, end, tether.tickCount + partialTick);
        super.render(tether, yaw, partialTick, pose, buffers, packedLight);
    }

    @Override public ResourceLocation getTextureLocation(BloodGrabTendril entity) { return TEXTURE; }
}
