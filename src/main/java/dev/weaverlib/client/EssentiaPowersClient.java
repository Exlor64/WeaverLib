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
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class EssentiaPowersClient {
    private static final java.util.Map<String, AerCue> AER_CUES = new java.util.HashMap<>();
    private int drainCooldown;
    private boolean windCharging;
    private boolean aerGliding;
    private boolean aerShielding;
    private boolean jumpKeyWasDown;
    private long lastAerJumpTap = Long.MIN_VALUE;
    EssentiaPowersClient(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::click);
        NeoForge.EVENT_BUS.addListener(this::mouseButton);
        NeoForge.EVENT_BUS.addListener(this::hud);
        NeoForge.EVENT_BUS.addListener(this::renderAuraNodes);
        NeoForge.EVENT_BUS.addListener(this::renderAerVisuals);
        dev.weaverlib.essentia.AerVisual.receiver(EssentiaPowersClient::receiveAerVisual);
    }

    private static void receiveAerVisual(dev.weaverlib.essentia.AerVisual visual) {
        String key = visual.effect() + ":" + visual.entityId();
        Minecraft client = Minecraft.getInstance();
        long now = client.level == null ? 0 : client.level.getGameTime();
        if (!visual.active()) AER_CUES.remove(key);
        else {
            AerCue previous = AER_CUES.get(key);
            AER_CUES.put(key, new AerCue(visual,
                previous == null ? now : previous.started));
        }
    }

    private void renderAerVisuals(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) { AER_CUES.clear(); return; }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = client.level.getGameTime();
        var camera = event.getCamera().getPosition();
        var pose = event.getPoseStack();
        var buffers = client.renderBuffers().bufferSource();
        var mesh = buffers.getBuffer(AerMesh.layer());
        var iterator = AER_CUES.entrySet().iterator();
        var activeGliders = new java.util.HashSet<Integer>();
        while (iterator.hasNext()) {
            AerCue cue = iterator.next().getValue();
            var visual = cue.visual;
            var entity = client.level.getEntity(visual.entityId());
            boolean persistent = visual.effect() == dev.weaverlib.essentia.AerVisual.SHIELD
                || visual.effect() == dev.weaverlib.essentia.AerVisual.GLIDE
                || visual.effect() == dev.weaverlib.essentia.AerVisual.FLIGHT;
            double age = now + partial - cue.started;
            if (entity == null || !entity.isAlive() || entity.distanceToSqr(camera) > 280 * 280
                    || (!persistent && age >= visual.duration())) { iterator.remove(); continue; }
            var poseFrame = pose.last();
            Vec3 at = entity.getPosition(partial);
            if (visual.effect() == dev.weaverlib.essentia.AerVisual.SLASH
                    || visual.effect() == dev.weaverlib.essentia.AerVisual.BLADE) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                Vec3 center = visual.origin().add(visual.direction().scale(visual.duration() * 1.25 * progress))
                    .subtract(camera);
                AerMesh.blade(mesh, mesh, poseFrame, center, visual.direction(), visual.axis(),
                    visual.scale(), 1 - progress * .25);
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.GUST) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                AerMesh.cone(mesh, mesh, poseFrame, visual.origin().subtract(camera),
                    visual.direction(), visual.axis(), visual.scale(), progress, .95);
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.BURST) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                AerMesh.burst(mesh, mesh, poseFrame, visual.origin().subtract(camera),
                    visual.scale() * progress, progress, .75 * (1 - progress));
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.VACUUM) {
                double fade = Math.clamp(1.0 - age / Math.max(1, visual.duration()), 0.0, 1.0);
                AerMesh.vortex(mesh, mesh, poseFrame, visual.origin().subtract(camera),
                    visual.scale(), age, fade);
            } else {
                Vec3 center = at.subtract(camera).add(0, entity.getBbHeight() * .5, 0);
                if (visual.effect() == dev.weaverlib.essentia.AerVisual.SHIELD)
                    AerMesh.bubble(mesh, mesh, poseFrame, center, age, 1.0);
                else if (visual.effect() == dev.weaverlib.essentia.AerVisual.GLIDE) {
                    activeGliders.add(entity.getId());
                    AerGlideTrails.sample(entity, partial, now + partial);
                    Vec3 motion = entity.getDeltaMovement().multiply(1, 0, 1);
                    AerMesh.current(mesh, mesh, poseFrame, center,
                        motion.lengthSqr() > .01 ? motion.normalize() : entity.getLookAngle(), age, .95);
                } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.FLIGHT)
                    AerMesh.spiral(mesh, mesh, poseFrame, center, age, .95);
            }
        }
        AerGlideTrails.render(mesh, pose.last(), camera, now + partial, activeGliders);
        buffers.endBatch(AerMesh.layer());
    }

    private record AerCue(dev.weaverlib.essentia.AerVisual visual, long started) {}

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
        if (aerGliding && canUseAer(client)) {
            PacketDistributor.sendToServer(new dev.weaverlib.essentia.AerGlideInput(
                client.options.keyUp.isDown(), client.options.keyDown.isDown(),
                client.options.keyLeft.isDown(), client.options.keyRight.isDown(),
                client.options.keyJump.isDown()));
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
        if (ready(client) && dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player)
                && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                    == dev.weaverlib.essentia.EssentiaAspect.AER) {
            if (jumpDown && !jumpKeyWasDown) {
                long now = client.level.getGameTime();
                boolean quickSecondTap = lastAerJumpTap != Long.MIN_VALUE && now - lastAerJumpTap <= 7;
                if (quickSecondTap && !client.player.onGround() && !aerGliding) {
                    PacketDistributor.sendToServer(new EssentiaAction(EssentiaAction.AER_FLIGHT_TOGGLE));
                    lastAerJumpTap = Long.MIN_VALUE;
                } else {
                    lastAerJumpTap = now;
                }
            }
        } else {
            lastAerJumpTap = Long.MIN_VALUE;
        }
        jumpKeyWasDown = jumpDown;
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
        var aspectKey = net.minecraft.resources.ResourceKey.create(IAspect.REGISTRY_KEY, aspect.thaumaturgeId());
        int color = client.level.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY)
            .getHolderOrThrow(aspectKey).value().color();
        var graphics = event.getGuiGraphics();
        int centerX = graphics.guiWidth() / 2;
        int top = graphics.guiHeight() - 57;
        drawEssentiaOrb(graphics, centerX, top, color,
            reserve / (float) Math.max(1, maxReserve),
            dev.weaverlib.essentia.EssentiaInfusion.abilitiesEnabled(client.player));
        if (client.options.keyUse.isDown() && client.player.isShiftKeyDown()
                && client.player.getMainHandItem().isEmpty() && client.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && client.level.getBlockEntity(hit.getBlockPos()) instanceof BlockEntityNode
                && maxReserve < dev.weaverlib.essentia.EssentiaInfusion.MAX_RESERVE_CAPACITY) {
            var hint = net.minecraft.network.chat.Component.translatable("weaverlib.essentia.nurture_progress",
                dev.weaverlib.essentia.EssentiaInfusion.nodeNurturingProgress(client.player), 10);
            int hintWidth = client.font.width(hint);
            int hintY = top - 12;
            graphics.drawString(client.font, hint, centerX - hintWidth / 2, hintY, 0xFFE7D4B4, true);
        }
    }

    private static void drawEssentiaOrb(net.minecraft.client.gui.GuiGraphics graphics, int centerX,
            int top, int aspectColor, float reservePercent, boolean powersActive) {
        final int outerRadius = 10;
        final int innerRadius = 8;
        int border = powersActive ? 0xFFFFFFFF : shadeColor(aspectColor, 0.24F);
        int darkEssentia = shadeColor(aspectColor, 0.32F);
        int brightEssentia = mixColor(aspectColor, 0xFFFFFFFF, 0.20F);
        int fillRows = Math.round(Math.clamp(reservePercent, 0.0F, 1.0F) * (innerRadius * 2 + 1));

        for (int dy = -outerRadius; dy <= outerRadius; dy++) {
            int halfWidth = (int) Math.floor(Math.sqrt(outerRadius * outerRadius - dy * dy));
            graphics.fill(centerX - halfWidth, top + outerRadius + dy,
                centerX + halfWidth + 1, top + outerRadius + dy + 1, border);
        }

        for (int dy = -innerRadius; dy <= innerRadius; dy++) {
            int halfWidth = (int) Math.floor(Math.sqrt(innerRadius * innerRadius - dy * dy));
            int rowY = top + outerRadius + dy;
            graphics.fill(centerX - halfWidth, rowY, centerX + halfWidth + 1, rowY + 1, darkEssentia);
            if (dy + innerRadius >= innerRadius * 2 + 1 - fillRows) {
                float centerGlow = 0.08F + 0.14F * (1.0F - Math.abs(dy) / (float) innerRadius);
                int rowColor = mixColor(brightEssentia, 0xFFFFFFFF, centerGlow);
                graphics.fill(centerX - halfWidth, rowY, centerX + halfWidth + 1, rowY + 1, rowColor);
            }
        }

        // A compact central highlight gives the filled orb a softly luminous core.
        int coreColor = mixColor(aspectColor, 0xFFFFFFFF, 0.42F);
        for (int dy = -3; dy <= 3; dy++) {
            if (dy + innerRadius < innerRadius * 2 + 1 - fillRows) continue;
            int halfWidth = (int) Math.floor(Math.sqrt(9 - dy * dy));
            int rowY = top + outerRadius + dy;
            graphics.fill(centerX - halfWidth, rowY, centerX + halfWidth + 1, rowY + 1, coreColor);
        }
    }

    private static int shadeColor(int color, float factor) {
        int red = Math.round(((color >> 16) & 0xFF) * factor);
        int green = Math.round(((color >> 8) & 0xFF) * factor);
        int blue = Math.round((color & 0xFF) * factor);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private static int mixColor(int from, int to, float amount) {
        float t = Math.clamp(amount, 0.0F, 1.0F);
        int red = Math.round(((from >> 16) & 0xFF) * (1 - t) + ((to >> 16) & 0xFF) * t);
        int green = Math.round(((from >> 8) & 0xFF) * (1 - t) + ((to >> 8) & 0xFF) * t);
        int blue = Math.round((from & 0xFF) * (1 - t) + (to & 0xFF) * t);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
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
