package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellState;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import dev.weaverlib.PaladinRestrictions;
import dev.weaverlib.AccessRules;
import dev.weaverlib.WarpUnlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Native per-block fees must follow the same source as the spell that created the work. */
final class BlockCastPayment {
    private BlockCastPayment() {}
    static boolean owns(SpellState state){return BlockWorkRules.owns(WarpCasting.isWoven(state),Inscriptions.sourceId(state)!=null);}
    static boolean authorized(ServerPlayer p,ServerLevel level,SpellState state) {
        boolean inscribed=Inscriptions.sourceId(state)!=null;
        return BlockWorkRules.authorized(p.isAlive(),p.isSpectator(),level.getServer().getPlayerList().getPlayer(p.getUUID())==p,
            p.serverLevel()==level,AccessRules.restricted(PaladinRestrictions.blocked(p),inscribed),inscribed || !WarpCasting.isWoven(state) || WarpUnlock.check(p,false));
    }
    static boolean pay(ServerPlayer p,SpellState state,float raw,boolean commit) {
        if(!Float.isFinite(raw) || raw<0)return false;
        var source=Inscriptions.sourceId(state);
        if(source!=null)return Inscriptions.payContinuation(p,source,raw,commit);
        float cost=WarpCasting.continuationCost(state,raw);
        if(!Float.isFinite(cost) || cost<0)return false;
        if(p.isCreative())return true;
        if(WarpCasting.usesGrimoireFuel(state))return dev.weaverlib.angel.GrimoireItem.payVis(p,cost);
        try(Transaction transaction=Transaction.openRoot()) {
            float drained=AuraHelper.drainVis(p.serverLevel(),p.blockPosition(),cost,transaction);
            if(drained<cost)return false;
            if(commit)transaction.commit();
            return true;
        }
    }
}
