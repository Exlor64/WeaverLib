package dev.weaverlib.angel;

import dev.weaverlib.PaladinRestrictions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Payment entry points for invocations; transformation and flight keep their own costs. */
public final class AngelicCasting {
    private AngelicCasting() {}
    public static boolean ready(ServerPlayer p){return !dev.weaverlib.essentia.EssentiaInfusion.hasImbuement(p)
        && (DivineScroll.active(p)?p.isAlive() && !p.isSpectator():AngelicCastingRules.allowed(Angels.rank(p),p.isAlive(),p.isSpectator(),PaladinRestrictions.blocked(p)));}
    public static double power(Player p){if(p instanceof ServerPlayer server){var stored=DivineScroll.current(server);if(stored!=null)return stored.power();}return AngelicCastingRules.multiplier(Angels.transformed(p));}
    static int rank(ServerPlayer p){var s=DivineScroll.current(p);return s==null?Angels.rank(p):s.rank();}
    static boolean canPay(ServerPlayer p,double base){return canPay(p,base,power(p));}
    static boolean canPay(ServerPlayer p,double base,double strength){return ready(p) && (DivineScroll.active(p)?DivineScroll.payment(p,base,false):AngelFuel.pay(p,AngelicCastingRules.scaled(base,strength),false));}
    static boolean pay(ServerPlayer p,double base){return pay(p,base,power(p));}
    static boolean pay(ServerPlayer p,double base,double strength){if(!ready(p))return false;boolean paid=DivineScroll.active(p)?DivineScroll.payment(p,base,true):AngelFuel.pay(p,AngelicCastingRules.scaled(base,strength),true);if(paid)DivineScroll.paid(p);return paid;}
    static void remember(ServerPlayer p,String effect){Angels.data(p).putDouble("SpellPower_"+effect,power(p));DivineScroll.rememberEffect(p,effect);}
    static double remembered(ServerPlayer p,String effect){
        var data=Angels.data(p);return data.contains("SpellPower_"+effect)?Math.clamp(data.getDouble("SpellPower_"+effect),.75,1):1;
    }
}
