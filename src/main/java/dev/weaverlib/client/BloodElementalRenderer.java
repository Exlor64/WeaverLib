package dev.weaverlib.client;

import dev.weaverlib.boss.BloodElemental;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;

final class BloodElementalRenderer extends MobRenderer<BloodElemental, BloodElementalModel> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath("weaverlib", "textures/entity/blood_elemental.png");

    BloodElementalRenderer(EntityRendererProvider.Context context) {
        super(context, new BloodElementalModel(context.bakeLayer(BloodElementalModel.LAYER_LOCATION)), 2.2F);
    }

    @Override public boolean shouldRender(BloodElemental entity, Frustum frustum, double x, double y, double z) {
        if (entity.mistRadius() > 0) return frustum.isVisible(entity.getBoundingBox().inflate(entity.mistRadius() + 2));
        return super.shouldRender(entity, frustum, x, y, z);
    }

    @Override public void render(BloodElemental entity, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int packedLight) {
        super.render(entity, yaw, partialTick, pose, buffers, packedLight);
        BloodTendrilVisual.render(entity, pose, buffers, partialTick);
        BloodMistVisual.render(entity, pose, buffers, packedLight, partialTick);
    }

    @Override public ResourceLocation getTextureLocation(BloodElemental entity) { return TEXTURE; }
}
