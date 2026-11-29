package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.weaverlib.WeaverLib;
import dev.weaverlib.angel.AngelItems;
import dev.weaverlib.angel.DivineItemRules;
import dev.weaverlib.angel.SunstoneItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Charging textures and Ex's luminous halo, baked once per player renderer. */
final class DivineItemVisuals extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    private final ModelPart halo;
    DivineItemVisuals(PlayerRenderer renderer){
        super(renderer);halo=HaloModel.createBodyLayer().bakeRoot().getChild("halo");
        // Rebase Blockbench's floor pivot before attaching above the animated head.
        halo.y=0;
    }
    static void setup(FMLClientSetupEvent e){e.enqueueWork(()->ItemProperties.register(AngelItems.UNCHARGED.get(),ResourceLocation.fromNamespaceAndPath(WeaverLib.ID,"sun_charge"),(s,l,p,seed)->DivineItemRules.stage(SunstoneItem.charge(s))/4F));}
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,float walk,float amount,float partial,float age,float yaw,float pitch){
        if(player.isInvisible() || !AngelItems.halo(player))return;
        pose.pushPose();getParentModel().head.translateAndRotate(pose);
        pose.translate(0,-.625,0);
        pose.scale(.5F,.5F,.5F);
        halo.render(pose,buffers.getBuffer(HaloGlow.body()),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        HaloGlow.render(buffers.getBuffer(AngelMesh.layer()),pose.last());
        pose.popPose();
    }
}
