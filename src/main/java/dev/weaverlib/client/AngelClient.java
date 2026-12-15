package dev.weaverlib.client;

import dev.weaverlib.boss.BloodElemental;

import com.mojang.blaze3d.platform.InputConstants;
import dev.weaverlib.angel.AngelAction;
import dev.weaverlib.angel.AngelBurst;
import dev.weaverlib.angel.AngelHudConfig;
import dev.weaverlib.angel.PyraCharge;
import dev.weaverlib.angel.Angels;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class AngelClient {
    private final KeyMapping wheel = new KeyMapping("key.weaverlib.angel", InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_V, "key.categories.weaverlib");
    private final AngelVisuals visuals = new AngelVisuals();
    private boolean wasSprint;
    private boolean wheelHeld;
    private boolean defending;
    private boolean dashing;
    private float guardPose;

    AngelClient(IEventBus bus) {
        bus.addListener(this::keys);
        bus.addListener(this::registerGrimoireLayer);
        bus.addListener(DivineItemVisuals::setup);
        bus.addListener(this::layers);
        bus.addListener(this::registerBossLayers);
        bus.addListener(this::renderers);
        bus.addListener(PyraFire::shaders);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::click);
        NeoForge.EVENT_BUS.addListener(this::hud);
        NeoForge.EVENT_BUS.addListener(BloodMistVisual::overlay);
        NeoForge.EVENT_BUS.addListener(this::hands);
        NeoForge.EVENT_BUS.addListener(visuals::render);
        NeoForge.EVENT_BUS.addListener(ChainAttackVisual::render);
        NeoForge.EVENT_BUS.addListener(RetaliationVisual::render);
        AngelBurst.receiver(visuals::receive);
    }

    private void registerGrimoireLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GrimoireModel.LAYER_LOCATION,GrimoireModel::createBodyLayer);
        event.registerLayerDefinition(BloodElementalModel.LAYER_LOCATION,BloodElementalModel::createBodyLayer);
    }

    private void registerBossLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BloodSpikeModel.LAYER_LOCATION,BloodSpikeModel::createBodyLayer);
    }

    private void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(dev.weaverlib.angel.RetributionCombat.BINDING.get(), ChainBindingRenderer::new);
        e.registerEntityRenderer(dev.weaverlib.angel.CelestialSpells.ANCHOR.get(), CelestialRenderer::new);
        e.registerEntityRenderer(BloodElemental.TYPE.get(), BloodElementalRenderer::new);
        e.registerEntityRenderer(BloodElemental.BLOOD_SPIKE.get(), BloodSpikeRenderer::new);
        e.registerEntityRenderer(BloodElemental.GRAB_TENDRIL.get(), BloodGrabTendrilRenderer::new);
    }

    private void keys(RegisterKeyMappingsEvent e) {
        e.register(wheel);
    }

    private void layers(EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new AngelWings(renderer));
                renderer.addLayer(new AngelShackles(renderer));
                renderer.addLayer(new DivineItemVisuals(renderer));
            }
        }
    }

    private void click(InputEvent.InteractionKeyMappingTriggered e) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (client.screen != null || player == null || !player.isAlive() || (!Angels.view(player).active() && !(e.isAttack() && dev.weaverlib.angel.RadiantSpells.hurricane(player)))
                || !player.getMainHandItem().isEmpty()) return;
        if(e.isAttack() && client.hitResult instanceof net.minecraft.world.phys.EntityHitResult anchorHit
                && anchorHit.getEntity() instanceof dev.weaverlib.angel.CelestialEntity anchor
                && anchor.role()==dev.weaverlib.angel.CelestialEntity.CHAINS)return;
        if(e.isUseItem() && (dev.weaverlib.angel.DivineScroll.get(player.getMainHandItem())!=null
                || dev.weaverlib.angel.DivineScroll.get(player.getOffhandItem())!=null))return;
        // A bound angel must retain ordinary weapon/punch attacks against the restraint entity.
        if (e.isAttack() && client.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof dev.weaverlib.angel.ChainBinding chain && chain.owner() != player) return;
        if (e.isAttack() || e.isUseItem()) {
            e.setCanceled(true);
            e.setSwingHand(false);
            if (e.isAttack() && !Angels.view(player).fast()) send(AngelAction.ATTACK);
        }
    }

    private static void send(int action) {
        PacketDistributor.sendToServer(new AngelAction(action, 0));
    }

    private void tick(ClientTickEvent.Post e) {
        var client = Minecraft.getInstance();
        PyraTrails.tick(client.level);
        PyraSlashes.tick(client.level);
        PyraWingFire.tick(client.level);
        var player = client.player;
        boolean ready = player != null && player.isAlive() && !player.isSpectator()
            && client.getConnection() != null && client.isWindowActive();
        boolean held=held(client);
        while(wheel.consumeClick()) { /* Physical edge state also works while a Screen owns keyboard focus. */ }
        boolean wheelOpen=client.screen instanceof AngelWheel;
        boolean crouching=ready && (client.options.keyShift.isDown() || player.isShiftKeyDown()
            || held(client,client.options.keyShift));
        var action=AngelKeyInput.action(ready && Angels.view(player).rank()>0,held,wheelHeld,crouching,
            wheelOpen,client.screen!=null && !wheelOpen);
        if(action==AngelKeyInput.Action.RECAST) {
            if(wheelOpen)client.setScreen(null);
            send(AngelAction.RECAST);
        } else if(action==AngelKeyInput.Action.OPEN) {
            client.setScreen(new AngelWheel(this::held));
        }
        wheelHeld=held;
        if(client.screen instanceof AngelWheel wheel && (!ready || !held) && !wheel.toggleMode())client.setScreen(null);
        if (!ready) {
            if (client.getConnection() != null) {
                if (dashing) send(AngelAction.STOP_DASH);
                if (defending) send(AngelAction.CANCEL);
            }
            dashing = false;
            defending = false;
            wasSprint = false;
            guardPose = 0;
            return;
        }
        boolean active = Angels.view(player).active();
        boolean guard = active && client.screen == null && player.getMainHandItem().isEmpty()
            && client.options.keyUse.isDown();
        if (guard && (!defending || player.tickCount % 4 == 0)) send(AngelAction.DEFEND);
        if (!guard && defending) {
            boolean released = active && client.screen == null && player.getMainHandItem().isEmpty()
                && !player.isUsingItem() && !client.options.keyUse.isDown();
            send(released ? AngelAction.RELEASE : AngelAction.CANCEL);
        }
        defending = guard;
        boolean dash = active && Angels.view(player).fast() && client.screen == null
            && player.getMainHandItem().isEmpty() && !player.isUsingItem() && client.options.keyAttack.isDown();
        if (dash && (!dashing || player.tickCount % 4 == 0)) send(AngelAction.DASH);
        if (!dash && dashing) send(AngelAction.STOP_DASH);
        dashing = dash;
        float desiredGuard = Angels.view(player).defending() && !Angels.flying(player) && !Angels.inferno(player) && !Angels.retribution(player) ? 1 : 0;
        guardPose += Math.clamp(desiredGuard - guardPose, -.25F, .25F);
        boolean sprint = client.options.keySprint.isDown();
        if (active && client.screen == null && sprint && !wasSprint && !player.onGround()) {
            send(AngelAction.FLIGHT);
        }
        wasSprint = sprint;
        if (Angels.view(player).fast()) {
            player.getAbilities().flying = false;
            player.startFallFlying();
            Angels.accelerate(player, Angels.view(player).spin() > player.level().getGameTime());
        }
    }

    private boolean held(Minecraft client) {
        return held(client,wheel);
    }
    private boolean held(Minecraft client,KeyMapping binding) {
        if(!client.isWindowActive())return false;
        var key=binding.getKey();
        if(key.getType()==InputConstants.Type.MOUSE)
            return GLFW.glfwGetMouseButton(client.getWindow().getWindow(),key.getValue())==GLFW.GLFW_PRESS;
        if(key.getType()==InputConstants.Type.KEYSYM)
            return key.getValue()>=0 && InputConstants.isKeyDown(client.getWindow().getWindow(),key.getValue());
        return binding.isDown();
    }
    private boolean held(){return held(Minecraft.getInstance());}

    AngelWheel openGrimoireWheel(){return new AngelWheel(()->true,true,true);}

    private void hands(RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || !Angels.view(player).active()
                || !player.getMainHandItem().isEmpty()) return;
        if (Angels.retribution(player)) return;
        boolean aerialPyra = Angels.inferno(player) && player.getAbilities().flying && !Angels.view(player).fast();
        if (Angels.flying(player) && !aerialPyra) return;
        float attack = (float) ((player.level().getGameTime() + event.getPartialTick()
            - Angels.view(player).swing()) / 12.0);
        float sweep = attack >= 0 && attack < 1 ? (float) Math.sin(attack * Math.PI) : 0;
        if (Angels.inferno(player) && Angels.charge(player).active()) {
            event.setCanceled(true);
            if (!aerialPyra && event.getHand() == InteractionHand.MAIN_HAND) chargeHands(event, player);
            return;
        }
        if (guardPose <= 0 && sweep <= 0) return;
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        var poses = event.getPoseStack();
        boolean fire = Angels.inferno(player);
        boolean mundane = Angels.retribution(player);
        for (int pass = 0; pass < (mundane ? 1 : fire ? 3 : 2); pass++) {
            var buffer = event.getMultiBufferSource().getBuffer(mundane ? RetributionWings.layer() : pass == 0 ? AngelMesh.wingLayer()
                : pass == 1 ? AngelMesh.layer() : PyraFire.layer());
            for (int side = -1; side <= 1; side += 2) {
                poses.pushPose();
                boolean strikingWing = (Angels.view(player).wing() % 2 == 0 ? -1 : 1) == side;
                double strike = strikingWing && sweep > 0 ? attack : -1;
                // Match the depth-writing vane, glow and fire passes used in third person.
                poses.translate(0, -.04, -.08);
                poses.scale(side * .85F, -.85F, .85F);
                var formation = Angels.formation(player);
                double time = player.level().getGameTime() + event.getPartialTick();
                int pair = fire && sweep > 0 ? Angels.view(player).wing() / 2 : 0;
                long pattern = AngelFeathers.seed(player.getUUID().getMostSignificantBits(),
                    player.getUUID().getLeastSignificantBits(), pair, side);
                double growth = formation.started() < 0 ? 1 : AngelWingMotion.birthProgress(time - formation.started(), pair);
                var joints = AngelWingMotion.sample(player.tickCount * .12, 0, 0, 0, guardPose, strike, pair, side);
                if (aerialPyra && strike >= 0) joints = PyraWingMotion.slash(joints, strike);
                joints = AngelWingMotion.growing(joints, growth);
                if (mundane) RetributionWings.geometry(buffer, poses.last(), joints, event.getPackedLight());
                else if (pass == 0) AngelWings.geometry(buffer, poses, joints, fire, pattern);
                else if (pass == 1) AngelWings.glowGeometry(buffer, poses, joints, fire, pattern);
                else {
                    PyraWings.geometry(buffer, poses, joints, time, pattern);
                    PyraWingFire.capture(player, poses, joints, pattern, pair, side, true);
                    if (strike >= 0) PyraSlashes.sample(player, poses, joints, time, strike);
                }
                poses.popPose();
            }
        }
    }

    private static void chargeHands(RenderHandEvent event, net.minecraft.client.player.AbstractClientPlayer player) {
        var client = Minecraft.getInstance();
        if (!(client.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        var pose = event.getPoseStack();
        double radius = PyraCharge.orbRadius(Angels.charge(player).energy());
        double strain = radius / (.3 + radius);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * (.24 + strain * .12), -.46 - strain * .08, -.38);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-80));
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(side * -18));
            pose.scale(.85F,.85F,.85F);
            if (side < 0) renderer.renderLeftHand(pose,event.getMultiBufferSource(),event.getPackedLight(),player);
            else renderer.renderRightHand(pose,event.getMultiBufferSource(),event.getPackedLight(),player);
            pose.popPose();
        }
    }

    private void hud(RenderGuiEvent.Post e) {
        var client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui || client.player.isSpectator()) return;
        var view = Angels.view(client.player);
        if (view.rank() == 0) return;
        var graphics = e.getGuiGraphics();
        int capacity = Math.max(1, view.capacity());
        String mode = !view.active() ? "human" : Angels.retribution(client.player)
            ? view.fast() ? "retribution_fast" : "retribution" : Angels.inferno(client.player)
            ? view.fast() ? "pyra_fast" : "pyra" : view.fast() ? "fast" : "angel";
        var text = Component.translatable("weaverlib.angel.hud." + mode,
            String.format(java.util.Locale.ROOT, "%.1f", view.energy() / 100.0),
            String.format(java.util.Locale.ROOT, "%.1f", capacity / 100.0));
        int width = Math.max(90, client.font.width(text));
        var charge = Angels.charge(client.player);
        boolean showCharge = Angels.inferno(client.player) && charge.active();
        int chargeWidth = 0;
        Component chargeLabel = null;
        if (showCharge) {
            chargeLabel = Component.translatable("weaverlib.angel.pyra_charge",
                String.format(java.util.Locale.ROOT, "%.1f", charge.energy()));
            chargeWidth = Math.max(width, client.font.width(chargeLabel));
        }
        float scale = AngelHudConfig.SCALE.get().floatValue();
        int contentWidth = Math.max(width, chargeWidth);
        int maxX = Math.max(4, graphics.guiWidth() - (int)Math.ceil(contentWidth * scale) - 4);
        int configuredX = AngelHudConfig.X.get();
        int x = configuredX == -1
            ? graphics.guiWidth() - (int)Math.ceil(width * scale) - 9
            : Math.clamp(configuredX, 4, maxX);
        int contentHeight = showCharge ? 41 : 19;
        int maxY = Math.max(0, graphics.guiHeight() - (int)Math.ceil(contentHeight * scale) - 3);
        int y = Math.clamp(AngelHudConfig.Y.get(), 0, maxY);

        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1.0F);
        graphics.fill(-4, 0, width + 4, 19, 0xAC21170E);
        graphics.drawString(client.font, text, 0, 3, 0xFFFFE4A5);
        graphics.fill(0, 14, width, 16, 0xFF645C55);
        graphics.fill(0, 14, width * view.energy() / (capacity * 100), 16, 0xFFFFCF71);
        if (Angels.inferno(client.player) && charge.active()) {
            int chargeX = configuredX == -1 ? width - chargeWidth : 0;
            graphics.fill(chargeX - 4, 21, chargeX + chargeWidth + 4, 41, 0xC4310C0C);
            graphics.drawString(client.font, chargeLabel, chargeX, 24, 0xFFFFAA65);
            graphics.fill(chargeX, 36, chargeX + chargeWidth, 38, 0xFF5D2323);
            graphics.fill(chargeX, 36,
                chargeX + (int)(chargeWidth * (1 - 1 / (1 + charge.energy() / 100))), 38, 0xFFF86024);
        }
        pose.popPose();
    }
}
