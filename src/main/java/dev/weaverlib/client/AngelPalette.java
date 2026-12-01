package dev.weaverlib.client;

/** Palette conversion for angel spells cast through the sentient Grimoire. */
final class AngelPalette {
    private AngelPalette() {}

    static int color(int original, boolean tome) {
        if (!tome) return original;
        int rgb = original & 0xFFFFFF;
        int red = rgb >> 16 & 0xFF;
        int green = rgb >> 8 & 0xFF;
        int blue = rgb & 0xFF;
        double luminance = (red * .2126 + green * .7152 + blue * .0722) / 255.0;
        if (luminance < .16) return 0x08040E;
        if (luminance < .38) return 0x1A0A2B;
        if (luminance < .62) return 0x4B167A;
        if (luminance < .84) return 0x8E39C9;
        return 0xD9B8FF;
    }
}
