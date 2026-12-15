package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.weaverlib.boss.BloodSpike;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class BloodSpikeRenderer extends EntityRenderer<BloodSpike> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "weaverlib", "textures/entity/blood_elemental.png");
    private final BloodSpikeModel model;

    BloodSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new BloodSpikeModel(context.bakeLayer(BloodSpikeModel.LAYER_LOCATION));
    }

    @Override public void render(BloodSpike spike, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        pose.scale(1.15F, 1.15F, 1.15F);
        model.setupAnim(spike, 0, 0, spike.tickCount + partialTick, 0, 0);
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
            packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();
        super.render(spike, yaw, partialTick, pose, buffers, packedLight);
    }

    @Override public ResourceLocation getTextureLocation(BloodSpike entity) { return TEXTURE; }
}
