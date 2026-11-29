package dev.weaverlib.essentia;

import net.minecraft.resources.ResourceLocation;

/** The primal aspects that can permanently attune a player through the ritual. */
public enum EssentiaAspect {
    NONE(""),
    AER("aer"),
    AQUA("aqua"),
    IGNIS("ignis"),
    TERRA("terra"),
    HERBA("herba"),
    VICTUS("victus");

    private final String id;

    EssentiaAspect(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public ResourceLocation thaumaturgeId() {
        return id.isEmpty() ? null : ResourceLocation.fromNamespaceAndPath("thaumaturge", id);
    }

    public static EssentiaAspect fromOrdinal(int ordinal) {
        EssentiaAspect[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : NONE;
    }
}
