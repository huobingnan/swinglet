package buddha.swinglet.component;

/**
 * ANSI SGR 样式快照。颜色使用抽象表示，具体色值由当前主题的调色板解析。
 */
record AnsiStyle(ColorSpec fg, ColorSpec bg, boolean bold, boolean dim, boolean italic,
                 boolean underline, boolean inverse, boolean strike) {

    enum ColorKind {
        DEFAULT,
        PALETTE,
        RGB
    }

    record ColorSpec(ColorKind kind, int index, int red, int green, int blue) {

        static final ColorSpec DEFAULT = new ColorSpec(ColorKind.DEFAULT, 0, 0, 0, 0);

        static ColorSpec palette(int index) {
            return new ColorSpec(ColorKind.PALETTE, index, 0, 0, 0);
        }

        static ColorSpec rgb(int red, int green, int blue) {
            return new ColorSpec(ColorKind.RGB, 0, red, green, blue);
        }
    }

    static final AnsiStyle EMPTY = new AnsiStyle(
            ColorSpec.DEFAULT, ColorSpec.DEFAULT,
            false, false, false, false, false, false);
}
