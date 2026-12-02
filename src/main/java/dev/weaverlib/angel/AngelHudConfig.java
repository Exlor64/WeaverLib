package dev.weaverlib.angel;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Client-side position and scale settings for the angel HUD. */
public final class AngelHudConfig {
    private static final ModConfigSpec CONFIG;
    public static final ModConfigSpec.IntValue X;
    public static final ModConfigSpec.IntValue Y;
    public static final ModConfigSpec.DoubleValue SCALE;

    static {
        var builder = new ModConfigSpec.Builder();
        X = builder.comment("Left position of the angel Grace bar in GUI pixels; -1 keeps it right-aligned.")
            .defineInRange("angelGraceBarX", -1, -1, 4096);
        Y = builder.comment("Top position of the angel Grace bar in GUI pixels.")
            .defineInRange("angelGraceBarY", 5, 0, 4096);
        SCALE = builder.comment("Scale of the angel Grace bar and its charge panel.")
            .defineInRange("angelGraceBarScale", 1.0, 0.5, 3.0);
        CONFIG = builder.build();
    }

    private AngelHudConfig() {}

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, CONFIG, "weaverlib-client.toml");
    }
}
