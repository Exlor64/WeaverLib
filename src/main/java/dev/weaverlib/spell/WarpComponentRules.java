package dev.weaverlib.spell;

import java.util.Collection;

/** Availability and bounded temporal scheduling, independent of the game runtime. */
public final class WarpComponentRules {
    private WarpComponentRules() {}
    public static int required(String part){return switch(part){case "mark","recall"->5;case "accelerate"->8;default->0;};}
    /** Whether the player has ever reached the threshold needed to unlock this component. */
    public static boolean qualifiesForUnlock(String part,int normal){return required(part)==0 || Math.max(0,normal)>=required(part);}
    /** Casting checks the saved unlock, not the player's current Normal Warp. */
    public static boolean available(String part,Collection<String> unlocked,boolean inscribed){
        return inscribed || required(part)==0 || unlocked.contains(part);
    }
    public static int duration(int seconds,float multiplier) {
        if(!Float.isFinite(multiplier) || multiplier<=0)return 0;
        return (int)Math.clamp(Math.round(Math.clamp(seconds,1,30)*20.0*multiplier),1,2400);
    }
    public static double extraRate(int rate,float power) {
        return Float.isFinite(power)?Math.clamp((Math.clamp(rate,2,8)-1)*(double)power,0,15):0;
    }
    public static double randomExtras(double extra,int randomTickSpeed){return Math.clamp(extra*Math.max(0,randomTickSpeed)/4096.0,0,15);}
    public static boolean validMark(double x,double y,double z,float yaw,float pitch) {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z) && Math.abs(x)<=30000000 && Math.abs(z)<=30000000
            && y>=-20000000 && y<=20000000 && Float.isFinite(yaw) && Float.isFinite(pitch);
    }
    public static final class Credit {
        private double remainder;
        public int step(double extra,int budget) {
            remainder=Math.min(15,remainder+Math.clamp(extra,0,15));
            int ready=(int)Math.floor(remainder+1e-9);
            remainder-=ready; // Drop work deferred by the shared budget; never build a catch-up burst.
            return Math.min(Math.max(0,budget),ready);
        }
    }
}
