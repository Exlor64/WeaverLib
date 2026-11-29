package dev.weaverlib.angel;

/** Shared, deterministic item accounting. Time is measured in loaded game ticks. */
public final class DivineItemRules {
    public static final int SUN_TICKS = 5 * 60 * 20;
    public static final double WEAVING_MULTIPLIER = 1.35;
    private DivineItemRules() {}
    public static double graceCost(double base, boolean halo) { return base * (halo ? .75 : 1); }
    public static double regeneration(double normal, boolean halo, boolean sunlight, boolean amulet) {
        return normal * (halo ? 2 : 1) * (sunlight ? 1 : amulet ? .25 : 0);
    }
    public static double amuletCapacity(double personalCapacity) {
        return Double.isFinite(personalCapacity) ? Math.max(0, personalCapacity) * 2 : 0;
    }
    public static int charge(int before, int elapsed, boolean sunny) {
        return (int)Math.clamp((long)Math.max(0,before) + (sunny ? Math.max(0,elapsed) : 0),0,SUN_TICKS);
    }
    public static int stage(int ticks) { return Math.clamp(ticks,0,SUN_TICKS) * 4 / SUN_TICKS; }
    public static float runeCost(float normal){return normal * 3 * (float)WEAVING_MULTIPLIER;}
    public static double inscriptionMultiplier(boolean efficient){return efficient?1.62:2.025;}
    public static int inscriptionCost(float normal,boolean efficient){
        // Rational prices avoid charging an extra battery point at exact integer boundaries.
        return (int)Math.ceil((double)normal*(efficient?162:2025)/(efficient?100:1000));
    }
    public static int soulCost(int minimum,int nativeCost){return (int)Math.min(Integer.MAX_VALUE,(Math.max(minimum,nativeCost)*135L+99)/100);}
    public static double scrollCost(double spellCost) { return spellCost * 1.5; }
    public static boolean validScroll(int spell,int rank,double power,double reserve,double budget) {
        if (spell<0 || spell>AngelSpellRules.RETRIBUTIVE_SMITE || rank<2 || rank>3
                || !Double.isFinite(power) || power<.75 || power>1
                || !Double.isFinite(reserve) || reserve<0 || reserve>AngelEnergy.capacity(rank)
                || !Double.isFinite(budget) || budget<=0) return false;
        for(int code=0;code<27;code++)if(AngelSpellRules.spell(code,rank)==spell)return true;
        return false;
    }
}
