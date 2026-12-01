package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import dev.weaverlib.WeaverLib;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Applies the health and armor consequences of Normal and Temporary Warp on the server. */
public final class WarpPenalty {
    private static final ResourceLocation HEALTH_PENALTY =
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "warp_health_penalty");
    private static final ResourceLocation ARMOR_PENALTY =
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "warp_armor_penalty");

    private WarpPenalty() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(WarpPenalty::onPlayerTick);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var warp = WarpHelper.getWarp(player);
        double reduction = WarpPenaltyRules.statReduction(
            WarpPenaltyRules.weightedWarp(warp.get(WarpType.NORMAL), warp.get(WarpType.TEMPORARY)));
        update(player.getAttribute(Attributes.MAX_HEALTH), HEALTH_PENALTY, reduction);
        update(player.getAttribute(Attributes.ARMOR), ARMOR_PENALTY, reduction);
    }

    private static void update(AttributeInstance attribute, ResourceLocation id, double reduction) {
        if (attribute == null) return;
        var current = attribute.getModifier(id);
        if (reduction == 0) {
            if (current != null) attribute.removeModifier(id);
            return;
        }
        double amount = -reduction;
        if (current != null && Double.compare(current.amount(), amount) == 0) return;
        attribute.removeModifier(id);
        attribute.addTransientModifier(new AttributeModifier(id, amount,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
}
