package buddha.swinglet.component;

import javax.swing.text.AttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.Color;
import java.awt.Font;

/**
 * 根据当前主题背景解析日志等级和 ANSI 颜色。
 */
final class LogPalette {

    private static final Color[] LIGHT_ANSI = {
            new Color(0x1F2937), new Color(0xB91C1C), new Color(0x15803D), new Color(0xA16207),
            new Color(0x1D4ED8), new Color(0xA21CAF), new Color(0x0E7490), new Color(0x6B7280),
            new Color(0x374151), new Color(0xDC2626), new Color(0x16A34A), new Color(0xCA8A04),
            new Color(0x2563EB), new Color(0xC026D3), new Color(0x0891B2), new Color(0x9CA3AF)
    };

    private static final Color[] DARK_ANSI = {
            new Color(0x6B7280), new Color(0xF87171), new Color(0x4ADE80), new Color(0xFBBF24),
            new Color(0x60A5FA), new Color(0xE879F9), new Color(0x22D3EE), new Color(0xE5E7EB),
            new Color(0x9CA3AF), new Color(0xFCA5A5), new Color(0x86EFAC), new Color(0xFDE68A),
            new Color(0x93C5FD), new Color(0xF0ABFC), new Color(0x67E8F9), new Color(0xF9FAFB)
    };

    private static final int[] XTERM_LEVELS = {0, 95, 135, 175, 215, 255};

    private final Color background;
    private final Color foreground;
    private final Font font;
    private final Color errorColor;
    private final Color warnColor;
    private final Color debugColor;
    private final Color[] ansiColors = new Color[256];

    LogPalette(Color background, Color foreground, Font font) {
        this.background = background != null ? background : Color.WHITE;
        this.foreground = foreground != null ? foreground : Color.BLACK;
        this.font = font != null ? font : new Font(Font.MONOSPACED, Font.PLAIN, 13);

        boolean dark = luminance(this.background) < 0.5f;
        this.errorColor = dark ? new Color(0xF87171) : new Color(0xB91C1C);
        this.warnColor = dark ? new Color(0xFBBF24) : new Color(0xB45309);
        this.debugColor = dark ? new Color(0x9CA3AF) : new Color(0x6B7280);

        Color[] base = dark ? DARK_ANSI : LIGHT_ANSI;
        System.arraycopy(base, 0, ansiColors, 0, Math.min(base.length, ansiColors.length));
        for (int index = 16; index < 256; index++) {
            ansiColors[index] = xtermColor(index);
        }
    }

    AttributeSet attributes(LogLevel level, AnsiStyle style) {
        Color fg = levelColor(level);
        Color bg = null;

        if (style.fg().kind() != AnsiStyle.ColorKind.DEFAULT) {
            fg = resolve(style.fg());
        }
        if (style.bg().kind() != AnsiStyle.ColorKind.DEFAULT) {
            bg = resolve(style.bg());
        }
        if (style.dim()) {
            fg = blend(fg, bg != null ? bg : background, 0.55f);
        }
        if (style.inverse()) {
            Color inverseForeground = bg != null ? bg : background;
            bg = fg;
            fg = inverseForeground;
        }

        SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setFontFamily(attributes, font.getFamily());
        StyleConstants.setFontSize(attributes, font.getSize());
        int fontStyle = font.getStyle()
                | (style.bold() ? Font.BOLD : 0)
                | (style.italic() ? Font.ITALIC : 0);
        StyleConstants.setBold(attributes, (fontStyle & Font.BOLD) != 0);
        StyleConstants.setItalic(attributes, (fontStyle & Font.ITALIC) != 0);
        StyleConstants.setForeground(attributes, fg);
        if (bg != null) {
            StyleConstants.setBackground(attributes, bg);
        }
        StyleConstants.setUnderline(attributes, style.underline());
        StyleConstants.setStrikeThrough(attributes, style.strike());
        return attributes;
    }

    private Color levelColor(LogLevel level) {
        return switch (level) {
            case TRACE, DEBUG -> debugColor;
            case WARN -> warnColor;
            case ERROR -> errorColor;
            case INFO -> foreground;
        };
    }

    private Color resolve(AnsiStyle.ColorSpec color) {
        if (color.kind() == AnsiStyle.ColorKind.PALETTE) {
            return ansiColors[Math.max(0, Math.min(color.index(), ansiColors.length - 1))];
        }
        if (color.kind() == AnsiStyle.ColorKind.RGB) {
            return new Color(clamp(color.red()), clamp(color.green()), clamp(color.blue()));
        }
        return foreground;
    }

    private static Color xtermColor(int index) {
        if (index < 232) {
            int value = index - 16;
            int red = XTERM_LEVELS[(value / 36) % 6];
            int green = XTERM_LEVELS[(value / 6) % 6];
            int blue = XTERM_LEVELS[value % 6];
            return new Color(red, green, blue);
        }
        int gray = 8 + (index - 232) * 10;
        return new Color(gray, gray, gray);
    }

    private static Color blend(Color first, Color second, float weight) {
        float inverse = 1f - weight;
        return new Color(
                Math.round(first.getRed() * weight + second.getRed() * inverse),
                Math.round(first.getGreen() * weight + second.getGreen() * inverse),
                Math.round(first.getBlue() * weight + second.getBlue() * inverse));
    }

    private static float luminance(Color color) {
        return (0.299f * color.getRed() + 0.587f * color.getGreen() + 0.114f * color.getBlue()) / 255f;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(value, 255));
    }
}
