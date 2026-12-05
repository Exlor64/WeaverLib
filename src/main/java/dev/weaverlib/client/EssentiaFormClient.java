package dev.weaverlib.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.weaverlib.essentia.EssentiaFormAction;
import dev.weaverlib.essentia.EssentiaNodeTap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.nodes.NodeModifier;
import com.leclowndu93150.thaumaturge.client.render.NodeAnimation;
import com.leclowndu93150.thaumaturge.client.render.blockentity.NodeRenderState;
import com.leclowndu93150.thaumaturge.client.render.blockentity.NodeRenderer;
import com.leclowndu93150.thaumaturge.content.item.ThaumometerItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class EssentiaFormClient {
    private int drainCooldown;
    private boolean jumpWasDown;
    private final KeyMapping toggle = new KeyMapping("key.weaverlib.essentia_form", InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_N, "key.categories.weaverlib");
    private final KeyMapping power = new KeyMapping("key.weaverlib.essentia_power", InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_B, "key.categories.weaverlib");

    EssentiaFormClient(IEventBus modBus) {
        modBus.addListener(this::registerKeys);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::click);
        NeoForge.EVENT_BUS.addListener(this::hud);
        NeoForge.EVENT_BUS.addListener(this::renderAuraNodes);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(toggle);
        event.register(power);
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (drainCooldown > 0) drainCooldown--;
        if (ready(client) && client.options.keyUse.isDown() && client.player.getMainHandItem().isEmpty()
                && drainCooldown == 0) {
            var hit = client.player.pick(client.player.blockInteractionRange(), 1.0F, false);
            if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK
                    && client.level.getBlockEntity(blockHit.getBlockPos()) instanceof BlockEntityNode) {
                PacketDistributor.sendToServer(new EssentiaNodeTap(blockHit.getBlockPos()));
                drainCooldown = 5;
            }
        }
        boolean jumpDown = client.player != null && client.options.keyJump.isDown();
        if (ready(client) && jumpDown && !jumpWasDown && !client.player.onGround()
                && dev.weaverlib.essentia.EssentiaInfusion.active(client.player)
                && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                    == dev.weaverlib.essentia.EssentiaAspect.AER) {
            PacketDistributor.sendToServer(new EssentiaFormAction(EssentiaFormAction.AER_JUMP));
        }
        jumpWasDown = jumpDown;
        while (toggle.consumeClick()) {
            if (ready(client)) PacketDistributor.sendToServer(new EssentiaFormAction(EssentiaFormAction.TOGGLE));
        }
        while (power.consumeClick()) {
            if (ready(client)) PacketDistributor.sendToServer(new EssentiaFormAction(EssentiaFormAction.POWER));
        }
    }

    private void click(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (client.screen != null || client.level == null || player == null || !player.isAlive()
                || !player.getMainHandItem().isEmpty() || event.getHand() != InteractionHand.MAIN_HAND
                || !dev.weaverlib.essentia.EssentiaInfusion.active(player)
                || dev.weaverlib.essentia.EssentiaInfusion.aspect(player)
                    != dev.weaverlib.essentia.EssentiaAspect.AER
                || (!event.isAttack() && !event.isUseItem())) return;

        if (event.isUseItem() && client.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && (client.level.getBlockState(hit.getBlockPos()).is(dev.weaverlib.essentia.EssentiaInfusion.TABLE.get())
                    || client.level.getBlockEntity(hit.getBlockPos()) instanceof BlockEntityNode)) return;

        int action = player.isShiftKeyDown()
            ? event.isUseItem() ? EssentiaFormAction.AER_WIND_BLADE : EssentiaFormAction.AER_REPULSE
            : event.isUseItem() ? EssentiaFormAction.AER_BLOCK_BURST : EssentiaFormAction.AER_AIR_PUSH;
        event.setCanceled(true);
        event.setSwingHand(false);
        PacketDistributor.sendToServer(new EssentiaFormAction(action));
    }

    private void hud(RenderGuiEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;
        var aspect = dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player);
        if (aspect == dev.weaverlib.essentia.EssentiaAspect.NONE) return;
        int reserve = dev.weaverlib.essentia.EssentiaInfusion.reserve(client.player);
        int maxReserve = dev.weaverlib.essentia.EssentiaInfusion.maxReserve(client.player);
        var text = net.minecraft.network.chat.Component.translatable("weaverlib.essentia.hud",
            net.minecraft.network.chat.Component.translatable("weaverlib.essentia.aspect." + aspect.id()),
            net.minecraft.network.chat.Component.translatable(dev.weaverlib.essentia.EssentiaInfusion.active(client.player)
                ? "weaverlib.essentia.active" : "weaverlib.essentia.inactive"), reserve, maxReserve);
        var graphics = event.getGuiGraphics();
        int x = 8, y = 8, width = Math.max(105, client.font.width(text) + 8);
        graphics.fill(x - 3, y - 3, x + width, y + 19, 0xA01E1429);
        graphics.drawString(client.font, text, x, y, 0xFFE7D4B4, false);
        graphics.fill(x, y + 12, x + width - 8, y + 15, 0xFF443B32);
        graphics.fill(x, y + 12, x + (width - 8) * reserve / Math.max(1, maxReserve),
            y + 15, 0xFFBDA46A);
        if (client.options.keyUse.isDown() && client.player.isShiftKeyDown()
                && client.player.getMainHandItem().isEmpty() && client.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && client.level.getBlockEntity(hit.getBlockPos()) instanceof BlockEntityNode
                && maxReserve < dev.weaverlib.essentia.EssentiaInfusion.MAX_RESERVE_CAPACITY) {
            var hint = net.minecraft.network.chat.Component.translatable("weaverlib.essentia.nurture_progress",
                dev.weaverlib.essentia.EssentiaInfusion.nodeNurturingProgress(client.player), 10);
            int hintWidth = client.font.width(hint) + 8;
            graphics.fill(x - 3, y + 21, x + hintWidth, y + 36, 0xA01E1429);
            graphics.drawString(client.font, hint, x, y + 24, 0xFFE7D4B4, false);
        }
    }

    private void renderAuraNodes(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft client = Minecraft.getInstance();
        var viewer = client.player;
        var level = client.level;
        if (viewer == null || level == null) return;
        boolean revealing = GogglesAccess.wearsRevealingGear(viewer)
            || viewer.getMainHandItem().getItem() instanceof ThaumometerItem
            || viewer.getOffhandItem().getItem() instanceof ThaumometerItem;
        if (!revealing) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var camera = event.getCamera().getPosition();
        var pose = event.getPoseStack();
        var buffers = client.renderBuffers().bufferSource();
        boolean rendered = false;
        for (var imbued : level.players()) {
            var aspect = dev.weaverlib.essentia.EssentiaInfusion.aspect(imbued);
            int capacity = dev.weaverlib.essentia.EssentiaInfusion.maxReserve(imbued);
            if (!imbued.isAlive() || aspect == dev.weaverlib.essentia.EssentiaAspect.NONE
                    || capacity > 1000 || imbued.distanceToSqr(viewer) > 64 * 64) continue;
            var aspectKey = net.minecraft.resources.ResourceKey.create(IAspect.REGISTRY_KEY, aspect.thaumaturgeId());
            IAspect primal = imbued.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY)
                .getHolderOrThrow(aspectKey).value();
            var state = new NodeRenderState();
            state.visible = true;
            state.depthIgnore = true;
            state.modifier = NodeModifier.BRIGHT;
            state.ticks = imbued.tickCount + partialTick;
            state.time = level.getGameTime();
            state.frameSeed = imbued.getId();
            state.alpha = NodeAnimation.opacity(1.0F, state.modifier, state.ticks);
            var layer = new NodeRenderState.AspectLayer();
            layer.color = primal.color();
            layer.amount = Math.clamp(capacity, 1, 50);
            layer.blend = primal.blend();
            state.layers.add(layer);

            var center = imbued.getPosition(partialTick).subtract(camera)
                .add(0, imbued.getBbHeight() * 0.58, 0);
            pose.pushPose();
            pose.translate(center.x, center.y, center.z);
            pose.mulPose(event.getCamera().rotation());
            pose.scale(0.5F, 0.5F, 0.5F);
            NodeRenderer.drawLayers(state, pose, buffers);
            pose.popPose();
            rendered = true;
        }
        if (rendered) buffers.endBatch();
    }

    private static boolean ready(Minecraft client) {
        return client.player != null && client.player.isAlive() && !client.player.isSpectator()
            && client.isWindowActive() && client.screen == null && client.getConnection() != null
            && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                != dev.weaverlib.essentia.EssentiaAspect.NONE;
    }
}
