package dev.weaverlib.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.leclowndu93150.thaumaturge.content.aura.BlockRechargePedestal;
import dev.weaverlib.CastInscription;
import dev.weaverlib.CastCurioInscription;
import dev.weaverlib.WeaverLib;
import dev.weaverlib.WarpUnlock;
import dev.weaverlib.ResearchRunes;
import dev.weaverlib.spell.Inscriptions;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod(value = WeaverLib.ID, dist = Dist.CLIENT)
public final class WeaverClient {
    private static WeaverClient INSTANCE;
    private final KeyMapping scribing =
        new KeyMapping("key.weaverlib.canvas", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K, "key.categories.weaverlib");

    private final KeyMapping castCurio =
        new KeyMapping("key.weaverlib.cast_curio", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J, "key.categories.weaverlib");

    private RuneCanvas canvas;
    private final AngelClient angelClient;

    public WeaverClient(IEventBus modBus) {
        INSTANCE=this;
        modBus.addListener(this::registerKeys);
        angelClient=new AngelClient(modBus);
        new EssentiaPowersClient(modBus);
        if (WeaverLib.hasGoety()) {
            SoulVision vision = new SoulVision();
            modBus.addListener(vision::registerReload);
            NeoForge.EVENT_BUS.addListener(vision::render);
            NeoForge.EVENT_BUS.addListener(vision::logout);
        }
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::useInscription);
        NeoForge.EVENT_BUS.addListener(this::onLogout);
        NeoForge.EVENT_BUS.addListener(this::channelHud);
    }

    /** Opens the persistent casting screen selected by an unchained Grimoire. */
    public static void openGrimoire(String mode) {
        var client=Minecraft.getInstance();
        var self=INSTANCE;
        if(self==null || client.player==null || client.level==null || client.screen!=null)return;
        if (dev.weaverlib.angel.GrimoireItem.WEAVING.equals(mode)
                && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                    != dev.weaverlib.essentia.EssentiaAspect.NONE) {
            client.player.displayClientMessage(Component.translatable("weaverlib.essentia.weaving_forbidden"), true);
            return;
        }
        if(dev.weaverlib.angel.GrimoireItem.WEAVING.equals(mode)
                && dev.weaverlib.angel.GrimoireItem.weaving(client.player)
                && WarpUnlock.canOpenCanvas(client.player)) {
            self.prepareCanvas(client);
            self.canvas.setAllRunes(WarpUnlock.hasAllRunes(client.player));
            self.canvas.syncResearchRunes(ResearchRunes.learned(client.player));
            self.canvas.setCanvasKey(self.scribing.getKey());
            self.canvas.beginCastingSession(true);
            client.setScreen(self.canvas);
        } else if(dev.weaverlib.angel.GrimoireItem.ANGELIC.equals(mode)
                && dev.weaverlib.angel.GrimoireItem.angelic(client.player)) {
            client.setScreen(self.angelClient.openGrimoireWheel());
        }
    }

    private void channelHud(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        var client=Minecraft.getInstance();
        if(client.player==null || client.level==null || client.options.hideGui)return;
        var view=dev.weaverlib.spell.ChannelSpells.view(client.player);if(!view.active())return;
        long left=Math.max(0,view.ends()-client.level.getGameTime());
        var text=net.minecraft.network.chat.Component.translatable(view.charged()?"weaverlib.channel_hud_charge":"weaverlib.channel_hud",
            String.format(java.util.Locale.ROOT,"%.1f",left/20.0));
        var g=event.getGuiGraphics();int x=g.guiWidth()/2,y=g.guiHeight()-86;
        int width=Math.max(110,client.font.width(text)+8);
        g.fill(x-width/2-3,y-3,x+width/2+3,y+16,0xB01E1429);
        g.drawCenteredString(client.font,text,x,y,0xFFE1BCFF);
        g.fill(x-width/2,y+12,x+width/2,y+14,0xFF4C395A);
        g.fill(x-width/2,y+12,x-width/2+(int)(width*Math.clamp(left/(double)Math.max(1,view.ends()-view.started()),0,1)),y+14,0xFFC87CFF);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(scribing);
        if (WeaverLib.hasCurios()) {
            event.register(castCurio);
        }
    }

    private void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        canvas = null;
    }

    private void useInscription(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft client = Minecraft.getInstance();
        if (!event.isUseItem() || client.player == null || client.level == null || client.player.isSpectator()
                || client.player.isShiftKeyDown()) {
            return;
        }
        var inscription = Inscriptions.get(client.player.getMainHandItem());
        if (inscription == null || (client.hitResult instanceof BlockHitResult hit
                && client.level.getBlockState(hit.getBlockPos()).getBlock() instanceof BlockRechargePedestal)) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (event.getHand() == InteractionHand.MAIN_HAND) {
            PacketDistributor.sendToServer(new CastInscription(inscription.id()));
        }
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if(client.player!=null && client.level!=null) {
            var research=ResearchRunes.learned(client.player);
            if(!research.isEmpty()) {
                prepareCanvas(client);
            }
            if(canvas!=null)canvas.syncResearchRunes(research);
        }
        while (castCurio.consumeClick()) {
            if (client.player != null && client.player.isAlive() && !client.player.isSpectator()
                    && client.isWindowActive() && client.screen == null && client.getConnection() != null) {
                PacketDistributor.sendToServer(CastCurioInscription.INSTANCE);
            }
        }
        boolean canOpen = client.player != null && client.player.isAlive() && !client.player.isSpectator()
            && WarpUnlock.canOpenCanvas(client.player);
        if (canvas != null && client.screen == canvas) {
            if (!canOpen) {
                client.setScreen(null);
            } else {
                canvas.setAllRunes(WarpUnlock.hasAllRunes(client.player));
            }
        }
        while (scribing.consumeClick()) {
            boolean usableInput = client.player != null && client.player.isAlive() && !client.player.isSpectator()
                && client.isWindowActive() && client.level != null && client.screen == null
                && client.getConnection() != null;
            if (usableInput && dev.weaverlib.essentia.EssentiaInfusion.hasImbuement(client.player)) {
                PacketDistributor.sendToServer(new dev.weaverlib.essentia.EssentiaAction(
                    dev.weaverlib.essentia.EssentiaAction.TOGGLE));
            } else if (usableInput && canOpen && scribing.isDown()) {
                prepareCanvas(client);
                canvas.setAllRunes(WarpUnlock.hasAllRunes(client.player));
                canvas.setCanvasKey(scribing.getKey());
                canvas.beginCastingSession(false);
                client.setScreen(canvas);
            }
        }
    }

    private void prepareCanvas(Minecraft client) {
        if(canvas==null)canvas=new RuneCanvas(client.gameDirectory.toPath().resolve("weaverlib")
            .resolve("rune-guides").resolve(client.player.getUUID()+".txt"));
    }
}
