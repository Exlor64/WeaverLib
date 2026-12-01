package dev.weaverlib;

import com.leclowndu93150.thaumaturge.api.spell.event.SpellNodeEvent;
import dev.weaverlib.angel.Angels;
import dev.weaverlib.angel.RadiantSpells;
import dev.weaverlib.angel.CelestialSpells;
import dev.weaverlib.spell.EternalSpells;
import dev.weaverlib.spell.Inscriptions;
import dev.weaverlib.spell.WarpCasting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The live command tag overrides learned powers and operator unlocks without erasing progression. */
public final class PaladinRestrictions {
    private PaladinRestrictions() {}
    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,PaladinRestrictions::tick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,PaladinRestrictions::node);
    }
    public static boolean blocked(Player player){return AccessRules.paladin(player.getTags());}
    public static boolean allow(ServerPlayer player,boolean inform) {
        if(!blocked(player))return true;
        if(inform)player.displayClientMessage(Component.literal("Paladins cannot weave directly or become angels."),true);
        return false;
    }
    private static void tick(PlayerTickEvent.Pre event) {
        if(event.getEntity() instanceof ServerPlayer player && blocked(player)) {
            WarpUnlock.syncCanvasAccess(player);
            EternalSpells.clearWoven(player);
            dev.weaverlib.spell.ChannelSpells.clearWoven(player);
            if(!dev.weaverlib.angel.DivineScroll.hasEffectSource(player,"smite"))player.removeEffect(RadiantSpells.RETRIBUTIVE_SMITE);
            if(!dev.weaverlib.angel.DivineScroll.hasEffectSource(player,"hurricane"))player.removeEffect(RadiantSpells.HURRICANE);
            if(!dev.weaverlib.angel.DivineScroll.hasEffectSource(player,"armor"))player.removeEffect(RadiantSpells.ARMOR);
            if(!dev.weaverlib.angel.DivineScroll.hasEffectSource(player,"retaliation"))player.removeEffect(CelestialSpells.RETALIATION);
            Angels.enforcePaladin(player);
        }
    }
    private static void node(SpellNodeEvent event) {
        var context=event.context();
        if(!(context.caster() instanceof ServerPlayer player))return;
        boolean imbuement = dev.weaverlib.essentia.EssentiaInfusion.hasImbuement(player);
        if (imbuement && (WarpCasting.isWoven(context.state()) || Inscriptions.sourceId(context.state()) != null
                || context.partKey().location().getNamespace().equals(WeaverLib.ID))) {
            event.setCanceled(true);
            EternalSpells.clearWoven(player);
            dev.weaverlib.spell.ChannelSpells.clearWoven(player);
            return;
        }
        if(!blocked(player))return;
        if(AccessRules.blocksNode(true,
                WarpCasting.isWoven(context.state()),Inscriptions.sourceId(context.state())!=null,
                context.partKey().location().getNamespace())) {
            event.setCanceled(true);
            EternalSpells.clearWoven(player);
            dev.weaverlib.spell.ChannelSpells.clearWoven(player);
        }
    }
}
