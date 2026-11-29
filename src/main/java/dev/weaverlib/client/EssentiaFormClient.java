package dev.weaverlib.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.weaverlib.essentia.EssentiaFormAction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class EssentiaFormClient {
    private final KeyMapping toggle = new KeyMapping("key.weaverlib.essentia_form", InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_N, "key.categories.weaverlib");
    private final KeyMapping power = new KeyMapping("key.weaverlib.essentia_power", InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_B, "key.categories.weaverlib");

    EssentiaFormClient(IEventBus modBus) {
        modBus.addListener(this::registerKeys);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::hud);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(toggle);
        event.register(power);
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        while (toggle.consumeClick()) {
            if (ready(client)) PacketDistributor.sendToServer(new EssentiaFormAction(EssentiaFormAction.TOGGLE));
        }
        while (power.consumeClick()) {
            if (ready(client)) PacketDistributor.sendToServer(new EssentiaFormAction(EssentiaFormAction.POWER));
        }
    }

    private void hud(RenderGuiEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;
        var aspect = dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player);
        if (aspect == dev.weaverlib.essentia.EssentiaAspect.NONE) return;
        int reserve = dev.weaverlib.essentia.EssentiaInfusion.reserve(client.player);
        var text = net.minecraft.network.chat.Component.translatable("weaverlib.essentia.hud",
            net.minecraft.network.chat.Component.translatable("weaverlib.essentia.aspect." + aspect.id()),
            net.minecraft.network.chat.Component.translatable(dev.weaverlib.essentia.EssentiaInfusion.active(client.player)
                ? "weaverlib.essentia.active" : "weaverlib.essentia.inactive"), reserve);
        var graphics = event.getGuiGraphics();
        int x = 8, y = 8, width = Math.max(105, client.font.width(text) + 8);
        graphics.fill(x - 3, y - 3, x + width, y + 19, 0xA01E1429);
        graphics.drawString(client.font, text, x, y, 0xFFE7D4B4, false);
        graphics.fill(x, y + 12, x + width - 8, y + 15, 0xFF443B32);
        graphics.fill(x, y + 12, x + (width - 8) * reserve / dev.weaverlib.essentia.EssentiaInfusion.CAPACITY,
            y + 15, 0xFFBDA46A);
    }

    private static boolean ready(Minecraft client) {
        return client.player != null && client.player.isAlive() && !client.player.isSpectator()
            && client.isWindowActive() && client.screen == null && client.getConnection() != null
            && dev.weaverlib.essentia.EssentiaInfusion.aspect(client.player)
                != dev.weaverlib.essentia.EssentiaAspect.NONE;
    }
}
