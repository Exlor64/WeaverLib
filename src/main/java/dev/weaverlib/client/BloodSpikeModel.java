package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.weaverlib.boss.BloodSpike;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

final class BloodSpikeModel extends EntityModel<BloodSpike> {
    static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
        ResourceLocation.fromNamespaceAndPath("weaverlib", "blood_spike"), "main");
    private final ModelPart spike;

    BloodSpikeModel(ModelPart root) { spike = root.getChild("spike"); }

    static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("spike", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F)
            .texOffs(20, 0).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(32, 0).addBox(-.5F, -11.0F, -.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(0, 10).addBox(-4.0F, -5.0F, -.5F, 1.5F, 2.0F, 1.0F)
            .texOffs(0, 10).addBox(2.5F, -5.0F, -.5F, 1.5F, 2.0F, 1.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override public void setupAnim(BloodSpike entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        spike.yRot = (float)Math.toRadians(entity.getYRot());
        spike.xRot = (float)Math.toRadians(entity.getXRot());
        float reveal = entity.riseDelay() > 0 ? .18F : 1.0F;
        spike.xScale = spike.yScale = spike.zScale = reveal;
    }

    @Override public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
            int packedLight, int packedOverlay, int packedColor) {
        spike.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
    }
}
