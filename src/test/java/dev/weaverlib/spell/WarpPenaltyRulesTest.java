package dev.weaverlib.spell;

public final class WarpPenaltyRulesTest {
    private static int checks;

    private static void check(boolean condition) {
        checks++;
        if (!condition) throw new AssertionError("Warp penalty check " + checks + " failed");
    }

    public static void run() {
        check(WarpPenaltyRules.weightedWarp(2, 30) == 230);
        check(Math.abs(WarpPenaltyRules.statReduction(230) - 0.575) < 1.0e-12);
        check(Math.abs(WarpPenaltyRules.statReduction(319) - 0.7975) < 1.0e-12);
        check(WarpPenaltyRules.statReduction(320) == 0.80);
        check(WarpPenaltyRules.statReduction(1000) == 0.80);
        check(WarpPenaltyRules.weightedWarp(-5, -2) == 0);
        check(WarpPenaltyRules.temporaryGain(1) == 1);
        check(WarpPenaltyRules.temporaryGain(10) == 1);
        check(WarpPenaltyRules.temporaryGain(11) == 2);
        check(WarpPenaltyRules.temporaryGain(75) == 8);
        check(WarpPenaltyRules.temporaryGain(100) == 8);
        check(WarpPenaltyRules.temporaryGain(0) == 1);
        System.out.println("Passed " + checks + " Warp weighting, penalty-cap, and complexity-gain checks.");
    }

    public static void main(String[] args) {
        run();
    }
}
