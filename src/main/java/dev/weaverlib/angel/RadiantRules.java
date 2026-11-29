package dev.weaverlib.angel;

/** Balance and geometry shared by the authoritative spells and their renderers. */
public final class RadiantRules {
    public static final int SHIELD_TICKS=600, HURRICANE_TICKS=400, SINK_TICKS=200,
        BARRICADE_TICKS=200, LIGHT_TICKS=1200, ARMOR_TICKS=400, SOLAR_TICKS=60;
    public static final double HURRICANE_RANGE=8, WALL_WIDTH=7, WALL_HEIGHT=3, WALL_DEPTH=.5, SOLAR_RANGE=32;
    public static final int CURSE_TICKS=1200;
    public static final int RETRIBUTIVE_TICKS=100;
    public static final double CURSE_ATTACK=.35, CURSE_ARMOR=.25, CURSE_SPEED=.20;
    private RadiantRules() {}
    /** A reserve sacrifice: carried fuel cannot replace the minimum personal Grace or any of the sacrifice. */
    public static double boonCost(double reserve) { return AngelicCastingRules.boonCost(reserve,true); }
    public static int boonTicks(double reserve) {
        return AngelicCastingRules.boonTicks(reserve,true);
    }
    public static boolean curseSun(boolean skylight,boolean fixedTime,long dayTime,boolean skyVisible,boolean overcast) {
        return skylight && !fixedTime && Math.floorMod(dayTime,24000)<12000 && skyVisible && !overcast;
    }
    public static boolean smiteReply(boolean warded,double damage,boolean attributed,boolean self,boolean recursive) {
        return warded && Double.isFinite(damage) && damage>0 && attributed && !self && !recursive;
    }
    public static double armorCost(double incoming) { return Double.isFinite(incoming) && incoming>0?incoming*3:0; }
    public static double wingScale(int remaining) {
        return remaining<=0?1:1+Math.clamp(Math.min(HURRICANE_TICKS-remaining,remaining)/8.0,0,1);
    }
    public static double transfer(double vis,double capacity) {
        if(!Double.isFinite(vis) || !Double.isFinite(capacity))return 0;
        return Math.max(0,Math.min(vis,capacity));
    }
    /** Spread displaced aura evenly, then use any remaining room without losing or inventing vis. */
    public static double[] distribution(double amount,double[] room) {
        double[] result=new double[room.length];
        if(!Double.isFinite(amount) || amount<=0 || room.length==0)return result;
        double remaining=amount,share=amount/room.length;
        for(int i=0;i<room.length;i++){result[i]=transfer(share,room[i]);remaining-=result[i];}
        for(int i=0;i<room.length && remaining>0;i++){double extra=transfer(remaining,room[i]-result[i]);result[i]+=extra;remaining-=extra;}
        return result;
    }
}
