package dev.weaverlib.spell;

/** Native block-work timing, with Weaver ownership and payment validation. */
public final class BlockWorkRules {
    private BlockWorkRules() {}
    public static boolean owns(boolean woven,boolean inscription){return woven || inscription;}
    public static boolean valid(float hardness,float strength){return Float.isFinite(hardness) && hardness>=0 && Float.isFinite(strength) && strength>0;}
    public static float durability(float hardness){return (float)Math.sqrt(hardness*100F);}
    public static int delay(float durability,float strength,int index){return (int)Math.min(Integer.MAX_VALUE,durability/strength/3F*Math.max(0,index));}
    public static boolean authorized(boolean alive,boolean spectator,boolean samePlayer,boolean sameLevel,boolean paladin,boolean unlocked){
        return alive && !spectator && samePlayer && sameLevel && !paladin && unlocked;
    }
    public static final class Progress {
        private final float maximum,strength;private float remaining;private int delay;
        public Progress(float durability,float strength,int delay){this.maximum=durability;this.remaining=durability;this.strength=strength;this.delay=Math.max(0,delay);}
        public boolean delayed(){if(delay<=0)return false;delay--;return true;}
        public boolean advance(){remaining-=strength;return remaining<=0;}
        public int cracks(){return (int)Math.clamp((1-remaining/Math.max(1,maximum))*10,0,9);}
    }
}
