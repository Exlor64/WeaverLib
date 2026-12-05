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
import com.mojang.blaze3d.vertex.VertexConsumer;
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
        var lines = buffers.getBuffer(net.minecraft.client.renderer.RenderType.lines());
        var iterator = AER_CUES.entrySet().iterator();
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
            Vec3 at = entity.getPosition(partial);
            if (visual.effect() == dev.weaverlib.essentia.AerVisual.SLASH) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                Vec3 center = visual.origin().add(visual.direction().scale(visual.duration() * 1.25 * progress))
                    .subtract(camera);
                drawSlash(lines, pose, center, visual.direction(), visual.axis(), visual.scale(), 0.62);
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.BLADE) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                Vec3 center = visual.origin().add(visual.direction().scale(visual.duration() * 1.25 * progress))
                    .subtract(camera);
                drawSlash(lines, pose, center, visual.direction(), visual.axis(), 1.25, 0.46 * (1 - progress * 0.5));
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.GUST) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                drawGust(lines, pose, visual.origin().subtract(camera), visual.direction(), visual.axis(),
                    visual.scale() * progress, 0.38);
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.BURST) {
                double progress = Math.clamp(age / Math.max(1, visual.duration()), 0, 1);
                drawBurst(lines, pose, visual.origin().subtract(camera), visual.scale() * progress,
                    0.48 * (1 - progress));
            } else if (visual.effect() == dev.weaverlib.essentia.AerVisual.VACUUM) {
                double fade = Math.clamp(1.0 - age / Math.max(1, visual.duration()), 0.0, 1.0);
                drawVacuum(lines, pose, visual.origin().subtract(camera), visual.scale(), age, 0.28 * fade);
            } else {
                Vec3 center = at.subtract(camera).add(0, entity.getBbHeight() * 0.5, 0);
                if (visual.effect() == dev.weaverlib.essentia.AerVisual.SHIELD)
                    drawShield(lines, pose, center, age, 0.34);
                else if (visual.effect() == dev.weaverlib.essentia.AerVisual.GLIDE)
                    drawGlide(lines, pose, center, entity.getLookAngle(), age, 0.38);
                else if (visual.effect() == dev.weaverlib.essentia.AerVisual.FLIGHT)
                    drawFlight(lines, pose, center, age, 0.38);
            }
        }
        buffers.endBatch(net.minecraft.client.renderer.RenderType.lines());
    }

    private static void drawSlash(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 center, Vec3 direction, Vec3 axis,
            double width, double alpha) {
        Vec3 normal = direction.cross(axis).normalize();
        for (int ribbon = -1; ribbon <= 1; ribbon++) {
            Vec3 offset = normal.scale(ribbon * 0.035);
            Vec3 previous = center.add(offset).add(axis.scale(-width * 0.5));
            for (int i = 1; i <= 10; i++) {
                double t = i / 10.0;
                Vec3 next = center.add(offset).add(axis.scale((t - 0.5) * width))
                    .add(direction.scale(Math.sin(t * Math.PI) * 0.07 * ribbon));
                line(out, pose, previous, next, 0.72, 0.88, 1.0, alpha * (ribbon == 0 ? 1 : 0.55));
                previous = next;
            }
        }
    }

    private static void drawGust(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 origin, Vec3 direction, Vec3 side,
            double distance, double alpha) {
        Vec3 up = direction.cross(side).normalize();
        Vec3 center = origin.add(direction.scale(distance));
        double radius = Math.max(0.12, distance * 0.48);
        for (int i = 0; i < 32; i++) {
            double a = Math.TAU * i / 32, b = Math.TAU * (i + 1) / 32;
            Vec3 p = center.add(side.scale(Math.cos(a) * radius)).add(up.scale(Math.sin(a) * radius));
            Vec3 q = center.add(side.scale(Math.cos(b) * radius)).add(up.scale(Math.sin(b) * radius));
            line(out, pose, p, q, 0.68, 0.84, 1.0, alpha);
        }
        for (int i = -1; i <= 1; i++) {
            Vec3 edge = side.scale(i * radius * 0.45).add(up.scale(Math.sqrt(1 - i * i * 0.18) * radius));
            line(out, pose, origin.add(direction.scale(distance * 0.12)).add(edge.scale(0.12)),
                center.add(edge), 0.72, 0.88, 1.0, alpha * 0.58);
        }
    }

    private static void drawVacuum(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 center, double radius, double age, double alpha) {
        for (int ring = 0; ring < 3; ring++) {
            double r = radius * (0.38 + ring * 0.25);
            double yScale = 0.55 + ring * 0.12;
            Vec3 previous = center.add(r, 0, 0);
            for (int i = 1; i <= 64; i++) {
                double a = Math.TAU * i / 64;
                Vec3 next = center.add(Math.cos(a) * r, Math.sin(a + age * 0.008) * r * yScale,
                    Math.sin(a) * r);
                line(out, pose, previous, next, 0.64, 0.82, 0.96, alpha * (1 - ring * 0.16));
                previous = next;
            }
        }
    }

    private static void drawBurst(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 center, double radius, double alpha) {
        for (int ring = 0; ring < 3; ring++) {
            double r = radius * (0.45 + ring * 0.25);
            Vec3 previous = center.add(r, 0, 0);
            for (int i = 1; i <= 48; i++) {
                double a = Math.TAU * i / 48;
                Vec3 next = center.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                line(out, pose, previous, next, 0.7, 0.87, 1.0, alpha * (1 - ring * 0.18));
                previous = next;
            }
        }
    }

    private static void drawShield(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 center, double age, double alpha) {
        for (int ring = -2; ring <= 2; ring++) {
            double latitude = ring * Math.PI / 8.0, radius = 0.86 * Math.cos(latitude);
            Vec3 previous = center.add(radius, 1.18 * Math.sin(latitude), 0);
            for (int i = 1; i <= 48; i++) {
                double a = Math.TAU * i / 48 + age * 0.002;
                Vec3 next = center.add(Math.cos(a) * radius, 1.18 * Math.sin(latitude), Math.sin(a) * radius);
                line(out, pose, previous, next, 0.7, 0.86, 1.0, alpha);
                previous = next;
            }
        }
        for (int meridian = 0; meridian < 4; meridian++) {
            double longitude = meridian * Math.PI / 2.0 + age * 0.001;
            Vec3 previous = center.add(Math.cos(longitude) * 0.86, -1.16, Math.sin(longitude) * 0.86);
            for (int i = 1; i <= 24; i++) {
                double a = -Math.PI / 2 + Math.PI * i / 24;
                Vec3 next = center.add(Math.cos(longitude) * 0.86 * Math.cos(a), 1.16 * Math.sin(a),
                    Math.sin(longitude) * 0.86 * Math.cos(a));
                line(out, pose, previous, next, 0.7, 0.86, 1.0, alpha * 0.6);
                previous = next;
            }
        }
    }

    private static void drawGlide(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 center, Vec3 direction, double age, double alpha) {
        Vec3 forward = direction.multiply(1, 0, 1).normalize();
        if (forward.lengthSqr() < 0.01) forward = new Vec3(0, 0, 1);
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        for (int ribbon = -1; ribbon <= 1; ribbon++) {
            Vec3 previous = center.add(side.scale(ribbon * 0.28)).add(0, -0.72, 0);
            for (int i = 1; i <= 18; i++) {
                double t = i / 18.0;
                Vec3 next = center.add(side.scale(ribbon * 0.28 + Math.sin(t * Math.PI * 2 + age * 0.025) * 0.06))
                    .add(forward.scale(-t * 1.4)).add(0, -0.72 + Math.sin(t * Math.PI) * 0.08, 0);
                line(out, pose, previous, next, 0.72, 0.88, 1.0, alpha * (ribbon == 0 ? 1 : 0.6));
                previous = next;
            }
        }
    }

    private static void drawFlight(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 center, double age, double alpha) {
        for (int ribbon = 0; ribbon < 3; ribbon++) {
            Vec3 previous = center.add(0.56, -0.78, 0);
            for (int i = 1; i <= 32; i++) {
                double t = i / 32.0, angle = t * Math.TAU * 1.2 + ribbon * Math.TAU / 3 + age * 0.006;
                double radius = 0.48 + 0.12 * Math.sin(t * Math.PI);
                Vec3 next = center.add(Math.cos(angle) * radius, -0.78 + t * 1.56, Math.sin(angle) * radius);
                line(out, pose, previous, next, 0.7, 0.85, 1.0, alpha);
                previous = next;
            }
        }
    }

    private static void line(VertexConsumer out,
            com.mojang.blaze3d.vertex.PoseStack pose, Vec3 from, Vec3 to,
            double red, double green, double blue, double alpha) {
        int a = (int) Math.round(Math.clamp(alpha, 0, 1) * 255);
        out.addVertex(pose.last().pose(), (float) from.x, (float) from.y, (float) from.z)
            .setColor((int)(red * 255), (int)(green * 255), (int)(blue * 255), a)
            .setNormal(pose.last(), 0, 1, 0);
        out.addVertex(pose.last().pose(), (float) to.x, (float) to.y, (float) to.z)
            .setColor((int)(red * 255), (int)(green * 255), (int)(blue * 255), a)
            .setNormal(pose.last(), 0, 1, 0);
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
                if (quickSecondTap && !client.player.onGround()) {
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
