package dev.weaverlib;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellNodeEvent;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import dev.weaverlib.spell.ChannelSpells;
import dev.weaverlib.spell.EternalSpells;
import dev.weaverlib.spell.Inscriptions;
import dev.weaverlib.spell.WarpComponentRules;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Normal Warp gates new direct spells; bound inscriptions keep their holder-independent access. */
public final class WarpComponents {
    private static final Map<UUID,Integer> NORMAL=new HashMap<>();
    private WarpComponents() {}
    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH,WarpComponents::node);
        NeoForge.EVENT_BUS.addListener(WarpComponents::tick);
        NeoForge.EVENT_BUS.addListener(WarpComponents::logout);
        NeoForge.EVENT_BUS.addListener(WarpComponents::stopping);
    }
    public static int normal(ServerPlayer player){return Math.max(0,WarpHelper.getWarp(player).get(WarpType.NORMAL));}
    public static boolean available(ServerPlayer player,String part){return WarpComponentRules.required(part)==0 || WarpComponentRules.available(part,normal(player),false);}
    public static boolean check(ServerPlayer player,Spell spell,boolean inscribed,boolean inform) {
        return checkNodes(player,List.of(spell.root()),inscribed,inform);
    }
    public static boolean checkNodes(ServerPlayer player,List<SpellNode> nodes,boolean inscribed,boolean inform) {
        if(inscribed)return true;
        int[] required={0};
        for(var root:nodes)root.forEach(n->{if(n.part().location().getNamespace().equals(WeaverLib.ID))
            required[0]=Math.max(required[0],WarpComponentRules.required(n.part().location().getPath()));});
        if(required[0]==0 || normal(player)>=required[0])return true;
        if(inform)player.displayClientMessage(Component.translatable("weaverlib.component_warp_required",required[0],normal(player)),true);
        return false;
    }
    private static void node(SpellNodeEvent event) {
        var ctx=event.context();
        if(!(ctx.caster() instanceof ServerPlayer p) || !ctx.partKey().location().getNamespace().equals(WeaverLib.ID)
                || WarpComponentRules.required(ctx.partKey().location().getPath())==0 || Inscriptions.sourceId(ctx.state())!=null)return;
        if(!WarpUnlock.check(p,false) || !checkNodes(p,List.of(ctx.node()),false,true)) {
            event.setCanceled(true);EternalSpells.clearWoven(p);ChannelSpells.clearWoven(p);
        }
    }
    private static void tick(PlayerTickEvent.Post e) {
        if(!(e.getEntity() instanceof ServerPlayer p) || p.tickCount%20!=0)return;
        int current=normal(p);Integer previous=NORMAL.put(p.getUUID(),current);
        if(previous==null || previous!=current)ResearchRunes.queue(p);
    }
    private static void logout(PlayerEvent.PlayerLoggedOutEvent e){NORMAL.remove(e.getEntity().getUUID());}
    private static void stopping(ServerStoppingEvent e){NORMAL.clear();}
}
