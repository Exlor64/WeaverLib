package dev.weaverlib.client;

import dev.weaverlib.essentia.EssentiaAction;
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
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class EssentiaPowersClient {
    private int drainCooldown;
    private boolean jumpWasDown;
    private boolean windCharging;
    private boolean aerGliding;
    private boolean aerShielding;
    private boolean flightChordWasDown;
    EssentiaPowersClient(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::click);
        NeoForge.EVENT_BUS.addListener(this::mouseButton);
        NeoForge.EVENT_BUS.addListener(this::hud);
        NeoForge.EVENT_BUS.addListener(this::renderAuraNodes);
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (drainCooldown > 0) drainCooldown--;
        if (windCharging && (!ready(client) || !client.options.keyAttack.isDown()
                || !client.player.getMainHandItem().isEmpty()
                || !dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player)
                || dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                    != dev.weaverlib.essentia.EssentiaAspect.AER)) {
            PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_WIND_CHARGE_RELEASE));
            windCharging = false;
        }
        if (aerGliding && (!canUseAer(client) || !client.isWindowActive()
                || GLFW.glfwGetMouseButton(client.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_MIDDLE)
                    != GLFW.GLFW_PRESS)) {
            stopAerGlide();
        }
        if (aerShielding && (!canUseAer(client) || !client.isWindowActive()
                || !client.options.keyUse.isDown() || !client.player.isShiftKeyDown())) {
            stopAerShield();
        }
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
        boolean flightChordDown = client.player != null && jumpDown && client.player.isShiftKeyDown();
        if (ready(client) && flightChordDown && !flightChordWasDown
                && dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player)
                && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                    == dev.weaverlib.essentia.EssentiaAspect.AER) {
            PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_FLIGHT_TOGGLE));
        }
        if (ready(client) && jumpDown && !jumpWasDown && !flightChordDown && !client.player.onGround()
                && dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player)
                && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                    == dev.weaverlib.essentia.EssentiaAspect.AER) {
            PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_JUMP));
        }
        jumpWasDown = jumpDown;
        flightChordWasDown = flightChordDown;
    }

    private void mouseButton(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE) return;
        Minecraft client = Minecraft.getInstance();
        if (event.getAction() == GLFW.GLFW_PRESS && canUseAer(client)) {
            event.setCanceled(true);
            if (!aerGliding) {
                PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_GLIDE_START));
                aerGliding = true;
            }
        } else if (event.getAction() == GLFW.GLFW_RELEASE && aerGliding) {
            event.setCanceled(true);
            stopAerGlide();
        }
    }

    private void stopAerGlide() {
        PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_GLIDE_STOP));
        aerGliding = false;
    }

    private void stopAerShield() {
        PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_SHIELD_STOP));
        aerShielding = false;
    }

    private static boolean canUseAer(Minecraft client) {
        return ready(client) && client.screen == null && client.player.getMainHandItem().isEmpty()
            && dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player)
            && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                == dev.weaverlib.essentia.EssentiaAspect.AER;
    }

    private void click(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (client.screen != null || client.level == null || player == null || !player.isAlive()
                || !player.getMainHandItem().isEmpty() || event.getHand() != InteractionHand.MAIN_HAND
                || !dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(player)
                || dev.weaverlib.essentia.EssentiaInfusion.aspect(player)
                    != dev.weaverlib.essentia.EssentiaAspect.AER
                || (!event.isAttack() && !event.isUseItem())) return;

        if (event.isUseItem() && client.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && (client.level.getBlockState(hit.getBlockPos()).is(dev.weaverlib.essentia.EssentiaInfusion.TABLE.get())
                    || client.level.getBlockEntity(hit.getBlockPos()) instanceof BlockEntityNode)) return;

        if (event.isUseItem() && player.isShiftKeyDown()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            if (!aerShielding) {
                PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_SHIELD_START));
                aerShielding = true;
            }
            return;
        }

        if (event.isAttack() && !player.isShiftKeyDown()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            if (!windCharging) {
                PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_WIND_CHARGE_START));
                windCharging = true;
            }
            return;
        }

        int action = player.isShiftKeyDown()
            ? event.isUseItem() ? EssentiaAction.AER_SHIELD_START : EssentiaAction.AER_VACUUM
            : event.isUseItem() ? EssentiaAction.AER_GUST : EssentiaAction.AER_AIR_PUSH;
        event.setCanceled(true);
        event.setSwingHand(false);
        PacketDistributor.sendToServer(new EssentiaAction(action));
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
            net.minecraft.network.chat.Component.translatable(
                dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player)
                    ? "weaverlib.essentia.abilities_enabled_short" : "weaverlib.essentia.abilities_disabled_short"),
            reserve, maxReserve);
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
