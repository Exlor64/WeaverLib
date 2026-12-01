package dev.weaverlib.spell;

/** Deterministic conversion from Thaumaturge Warp and woven complexity to Weaver consequences. */
public final class WarpPenaltyRules {
    public static final int MAX_COMPLEXITY = 75;
    public static final int POINTS_PER_NORMAL_WARP = 100;
    public static final double REDUCTION_PER_POINT = 0.0025;
    public static final double MAX_REDUCTION = 0.80;

    private WarpPenaltyRules() {}

    public static long weightedWarp(int normalWarp, int temporaryWarp) {
        return (long) Math.max(0, normalWarp) * POINTS_PER_NORMAL_WARP + Math.max(0, temporaryWarp);
    }

    public static double statReduction(long weightedWarp) {
        return Math.min(MAX_REDUCTION, Math.max(0L, weightedWarp) * REDUCTION_PER_POINT);
    }

    /** One Temporary Warp per ten points of spell complexity, rounded up. */
    public static int temporaryGain(int complexity) {
        int bounded = Math.clamp(complexity, 1, MAX_COMPLEXITY);
        return (bounded + 9) / 10;
    }
}
