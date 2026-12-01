package dev.weaverlib.angel;

/** Human guise changes spell potency and payment independently of wing and flight abilities. */
public final class AngelicCastingRules {
    private AngelicCastingRules() {}
    public static double multiplier(boolean transformed){return transformed?1:.75;}
    public static boolean allowed(int rank,boolean alive,boolean spectator,boolean paladin){return rank>0 && alive && !spectator && !paladin;}
    public static double scaled(double value,double strength){return value*strength;}
    public static double armoredDamage(double incoming,double strength){return incoming*(1-.5*strength);}
    public static int ticks(int value,double strength){return Math.max(1,(int)Math.floor(value*strength));}
    public static double boonCost(double reserve,boolean transformed) {
        return boonCost(reserve,transformed,1);
    }
    public static double boonCost(double reserve,boolean transformed,double graceCostMultiplier) {
        double factor=multiplier(transformed)*Math.clamp(graceCostMultiplier,.5,1);
        return Double.isFinite(reserve) && reserve>=300*factor?reserve*factor:-1;
    }
    public static int boonTicks(double reserve,boolean transformed) {
        return boonCost(reserve,transformed)<0?0:(int)Math.min(Integer.MAX_VALUE,Math.floor(reserve*4*multiplier(transformed)));
    }
    public static int boonTicks(double reserve,boolean transformed,double graceCostMultiplier) {
        return boonCost(reserve,transformed,graceCostMultiplier)<0?0
            :(int)Math.min(Integer.MAX_VALUE,Math.floor(reserve*4*multiplier(transformed)));
    }
}
