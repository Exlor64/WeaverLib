package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Lit, opaque feathers with shared surface samples and reusable vertex storage. */
final class RetributionWings {
    private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("weaverlib","textures/entity/angel_feather_white.png");
    private static final RenderType LAYER=RenderType.entityCutoutNoCull(WHITE);
    private static final RetributionFeatherMesh MESH=new RetributionFeatherMesh();
    private RetributionWings() {}
    static RenderType layer(){return LAYER;}
    static int color(AngelFeathers.Feather feather) {
        int gray=feather.covert()?66+feather.index()%7*5:23+feather.index()%6*5;
        return gray<<16|gray<<8|gray;
    }
    static void geometry(VertexConsumer buffer,PoseStack.Pose pose,AngelWingMotion.Joints joints,int light) {
        geometry(buffer,pose,joints,light,0);
    }
    static void geometry(VertexConsumer buffer,PoseStack.Pose pose,AngelWingMotion.Joints joints,int light,double distanceSquared) {
        MESH.build(joints,RetributionFeatherMesh.detail(distanceSquared));
        for(int quad=0;quad<MESH.quadCount();quad++) {
            if(!MESH.visible(quad))continue;
            int color=0xFF000000|MESH.color(quad);
            float nx=MESH.normal(quad,0),ny=MESH.normal(quad,1),nz=MESH.normal(quad,2);
            for(int corner=0;corner<4;corner++) {
                int index=MESH.vertex(quad,corner);
                buffer.addVertex(pose,(float)MESH.coordinate(index,0),(float)MESH.coordinate(index,1),(float)MESH.coordinate(index,2))
                    .setColor(color).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,nx,ny,nz);
            }
        }
    }
}
