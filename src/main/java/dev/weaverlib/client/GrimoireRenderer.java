package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.weaverlib.angel.GrimoireItem;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Renders the Blockbench book model and animates its chain, covers, and eye while held or displayed. */
public final class GrimoireRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath(
        "weaverlib","textures/item/grimoire.png");
    private final GrimoireModel model;

    public GrimoireRenderer(BlockEntityRenderDispatcher dispatcher,EntityModelSet models) {
        super(dispatcher,models);
        model=new GrimoireModel(models.bakeLayer(GrimoireModel.LAYER_LOCATION));
    }

    @Override
    public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,
            int light,int overlay) {
        pose.pushPose();
        pose.translate(.5,.5,.5);
        boolean firstPerson=context==ItemDisplayContext.FIRST_PERSON_LEFT_HAND
            || context==ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        boolean held=firstPerson || context==ItemDisplayContext.THIRD_PERSON_LEFT_HAND
            || context==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        // The yaw turns the pages toward the camera in first person. Third-person hand
        // transforms already orient the book for observers, so applying that turn there
        // makes the book appear edge-on/sideways to everyone else.
        if(firstPerson)pose.mulPose(Axis.YP.rotationDegrees(-90));
        pose.mulPose(Axis.XP.rotationDegrees(firstPerson?65:90));
        float scale=1.25F*2.5F/6.0F;
        pose.scale(scale,-scale,scale);
        pose.translate(0,-24.0F / 16.0F,0);
        if(context==ItemDisplayContext.GUI)pose.mulPose(Axis.ZP.rotationDegrees(-18));
        float age=(System.currentTimeMillis()%120000L)/50F;
        model.animate(age,!GrimoireItem.isUnchained(stack),held);
        model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),light,overlay,0xFFFFFFFF);
        pose.popPose();
    }
}
