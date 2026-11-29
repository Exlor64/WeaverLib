package dev.weaverlib.angel;

/** Awakening requires the death ritual as well as sufficient advancement-equivalent progression. */
public final class AngelRitualRules {
    private AngelRitualRules() {}
    public static boolean eligible(int points,boolean paladin,boolean alreadyAngel,boolean slowFalling,boolean moltenGold) {
        return points>=AngelLevels.ENTRY && !paladin && !alreadyAngel && slowFalling && moltenGold;
    }
    public static boolean confirmed(boolean deathClone,boolean candidate,boolean originalDead,boolean oldPaladin,boolean newPaladin) {
        return deathClone && candidate && originalDead && !oldPaladin && !newPaladin;
    }
    public static boolean touchesSurface(double bodyBottom,double bodyTop,double fluidBottom,double height) {
        return Double.isFinite(bodyBottom) && Double.isFinite(bodyTop) && Double.isFinite(fluidBottom)
            && Double.isFinite(height) && height>0 && height<=1 && bodyTop>bodyBottom && bodyTop>fluidBottom && bodyBottom<fluidBottom+height;
    }
}
