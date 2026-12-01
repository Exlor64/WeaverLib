package dev.weaverlib.spell;

/** Fixed-duration native channel and charge schedules, independent of client input rate. */
public final class ChannelRules {
    private ChannelRules() {}
    public static int ticks(int seconds){return Math.clamp(seconds,1,10)*20;}
    public static int cooldown(int nativeTicks){return Math.max(1,nativeTicks);}
    public static int interval(int nativeTicks){return Math.clamp(nativeTicks,4,12);}
    public static float share(int elapsed){return elapsed/20F;}
    public static float channelPower(int elapsed){return share(elapsed)*1.2F;}
    public static float charge(int elapsed,int chargeTicks){return Math.min(1,elapsed/(float)Math.max(1,chargeTicks));}
    public static float chargedPower(int elapsed,int chargeTicks){return .5F+charge(elapsed,chargeTicks);}
    public static float chargedCost(int elapsed,int chargeTicks){return .5F+.5F*charge(elapsed,chargeTicks);}
    public static boolean chargedReady(int elapsed,int chargeTicks){return charge(elapsed,chargeTicks)>=.25F;}
    public static double inheritedPrice(double quoted,double fullMultiplier,double quotedMultiplier) {
        if(!Double.isFinite(quoted) || !Double.isFinite(fullMultiplier) || !Double.isFinite(quotedMultiplier)
                || quoted<0 || fullMultiplier<0 || quotedMultiplier<0)return Double.NaN;
        if(quotedMultiplier==0)return fullMultiplier==0?0:Double.NaN;
        return quoted*fullMultiplier/quotedMultiplier;
    }
    public static <T> java.util.List<T> ancestors(T root,java.util.function.Predicate<T> marker,
            java.util.function.Function<T,java.util.List<T>> children,java.util.function.Predicate<T> include) {
        if(marker.test(root))return java.util.List.of();
        for(T child:children.apply(root)) {
            var path=ancestors(child,marker,children,include);
            if(path!=null) {
                var result=new java.util.ArrayList<T>();if(include.test(root))result.add(root);result.addAll(path);return java.util.List.copyOf(result);
            }
        }
        return null;
    }
}
