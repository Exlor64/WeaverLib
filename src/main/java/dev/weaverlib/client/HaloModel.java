package dev.weaverlib.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

final class HaloModel {
    private HaloModel() {
    }

    static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        meshDefinition.getRoot().addOrReplaceChild("halo", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0f, -2.0f, -8.0f, 2.0f, 2.0f, 16.0f, new CubeDeformation(0.0f)).texOffs(0, 18).addBox(7.0f, -2.0f, -8.0f, 2.0f, 2.0f, 16.0f, new CubeDeformation(0.0f)).texOffs(48, 50).addBox(-7.0f, -2.0f, 7.0f, 14.0f, 2.0f, 2.0f, new CubeDeformation(0.0f)).texOffs(48, 54).addBox(-7.0f, -2.0f, -9.0f, 14.0f, 2.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)24.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)128, (int)128);
    }
}

