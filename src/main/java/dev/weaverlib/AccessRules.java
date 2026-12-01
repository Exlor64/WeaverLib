package dev.weaverlib;

import java.util.Set;
import java.util.List;

/** Shared role and spell-origin policy; native Thaumaturge casting is separate from Weaver casting. */
public final class AccessRules {
    public static final List<String> OUTSIDE_JOURNAL = List.of(
        "lux", "sana", "pulse", "gaze", "surge", "null",
        "leap", "eternal", "halt", "inscribe", "erase", "channel");
    private AccessRules() {}
    public static boolean paladin(Set<String> tags){return tags.contains("paladin");}
    public static long warpProgress(int normal,int permanent,int temporary) {
        return (long)Math.max(0,normal)+Math.max(0,permanent)+Math.max(0,temporary);
    }
    public static boolean restricted(boolean paladin,boolean inscribed){return paladin && !inscribed;}
    public static boolean blocksNode(boolean paladin,boolean woven,boolean inscribed,String namespace) {
        return restricted(paladin,inscribed) && (woven || "weaverlib".equals(namespace));
    }
    public static int maximumComplexity(boolean paladin,int otherLimit) {
        return paladin ? Math.min(40,otherLimit) : otherLimit;
    }
}
