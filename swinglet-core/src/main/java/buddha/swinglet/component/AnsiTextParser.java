package buddha.swinglet.component;

import java.util.ArrayList;
import java.util.List;

/**
 * 流式解析终端文本：拆出普通文本、换行和回车，并处理 ANSI SGR 样式。
 */
final class AnsiTextParser {

    private static final int MAX_CSI_LENGTH = 256;
    private static final int MAX_OSC_LENGTH = 1024;
    private static final char ESC = '\u001B';

    enum TokenKind {
        TEXT,
        NEWLINE,
        CARRIAGE_RETURN
    }

    record Token(TokenKind kind, String text, AnsiStyle style) {
    }

    private enum State {
        TEXT,
        ESCAPE,
        CSI,
        OSC,
        OSC_ESCAPE,
        ESCAPE_INTERMEDIATE
    }

    private final StringBuilder csi = new StringBuilder();
    private final StringBuilder text = new StringBuilder();

    private State state = State.TEXT;
    private int oscLength;
    private boolean csiOverflow;
    private boolean pendingCarriageReturn;

    private AnsiStyle.ColorSpec foreground = AnsiStyle.ColorSpec.DEFAULT;
    private AnsiStyle.ColorSpec background = AnsiStyle.ColorSpec.DEFAULT;
    private boolean bold;
    private boolean dim;
    private boolean italic;
    private boolean underline;
    private boolean inverse;
    private boolean strike;

    List<Token> parse(String chunk) {
        List<Token> tokens = new ArrayList<>();
        for (int i = 0; i < chunk.length(); i++) {
            char c = chunk.charAt(i);
            if (pendingCarriageReturn) {
                pendingCarriageReturn = false;
                if (c == '\n') {
                    tokens.add(new Token(TokenKind.NEWLINE, null, snapshot()));
                    continue;
                }
                tokens.add(new Token(TokenKind.CARRIAGE_RETURN, null, snapshot()));
            }

            if (state == State.TEXT) {
                handleText(c, tokens);
            } else {
                handleEscape(c);
            }
        }
        flushText(tokens);
        return tokens;
    }

    void reset() {
        state = State.TEXT;
        csi.setLength(0);
        csiOverflow = false;
        oscLength = 0;
        pendingCarriageReturn = false;
        text.setLength(0);
        resetStyle();
    }

    private void handleText(char c, List<Token> tokens) {
        if (c == ESC) {
            flushText(tokens);
            state = State.ESCAPE;
        } else if (c == '\n') {
            flushText(tokens);
            tokens.add(new Token(TokenKind.NEWLINE, null, snapshot()));
        } else if (c == '\r') {
            flushText(tokens);
            pendingCarriageReturn = true;
        } else if (c == '\t' || (c >= 0x20 && c != 0x7F)) {
            text.append(c);
        }
    }

    private void handleEscape(char c) {
        switch (state) {
            case ESCAPE -> {
                if (c == '[') {
                    state = State.CSI;
                    csi.setLength(0);
                    csiOverflow = false;
                } else if (c == ']') {
                    state = State.OSC;
                    oscLength = 0;
                } else if (c >= 0x20 && c <= 0x2F) {
                    state = State.ESCAPE_INTERMEDIATE;
                } else if (c == ESC) {
                    // 连续的两个 ESC：保留新的转义起始状态
                } else {
                    state = State.TEXT;
                }
            }
            case ESCAPE_INTERMEDIATE -> {
                if (!(c >= 0x20 && c <= 0x2F)) {
                    state = State.TEXT;
                }
            }
            case CSI -> {
                if (c >= 0x20 && c <= 0x3F) {
                    if (!csiOverflow) {
                        if (csi.length() < MAX_CSI_LENGTH) {
                            csi.append(c);
                        } else {
                            csiOverflow = true;
                        }
                    }
                } else if (c >= 0x40 && c <= 0x7E) {
                    if (c == 'm' && !csiOverflow && isSgrParameters(csi)) {
                        applySgr(csi.toString());
                    }
                    state = State.TEXT;
                    csi.setLength(0);
                    csiOverflow = false;
                } else {
                    state = State.TEXT;
                    csi.setLength(0);
                    csiOverflow = false;
                }
            }
            case OSC -> {
                if (c == '\u0007') {
                    state = State.TEXT;
                } else if (c == ESC) {
                    state = State.OSC_ESCAPE;
                } else if (++oscLength > MAX_OSC_LENGTH) {
                    state = State.TEXT;
                }
            }
            case OSC_ESCAPE -> {
                if (c == '\\') {
                    state = State.TEXT;
                } else if (c != ESC) {
                    state = State.OSC;
                }
            }
            default -> state = State.TEXT;
        }
    }

    private boolean isSgrParameters(CharSequence parameters) {
        for (int i = 0; i < parameters.length(); i++) {
            char c = parameters.charAt(i);
            if (c != ';' && !(c >= '0' && c <= '9')) {
                return false;
            }
        }
        return true;
    }

    private void flushText(List<Token> tokens) {
        if (text.length() == 0) {
            return;
        }
        tokens.add(new Token(TokenKind.TEXT, text.toString(), snapshot()));
        text.setLength(0);
    }

    private AnsiStyle snapshot() {
        return new AnsiStyle(foreground, background, bold, dim, italic,
                underline, inverse, strike);
    }

    private void resetStyle() {
        foreground = AnsiStyle.ColorSpec.DEFAULT;
        background = AnsiStyle.ColorSpec.DEFAULT;
        bold = false;
        dim = false;
        italic = false;
        underline = false;
        inverse = false;
        strike = false;
    }

    private void applySgr(String parameters) {
        if (parameters.isEmpty()) {
            resetStyle();
            return;
        }
        String[] parts = parameters.split(";", -1);
        int index = 0;
        while (index < parts.length) {
            int code = parseCode(parts[index]);
            if (code < 0) {
                index++;
                continue;
            }
            if (code == 38 || code == 48) {
                index = applyExtendedColor(parts, index, code == 38);
                continue;
            }
            switch (code) {
                case 0 -> resetStyle();
                case 1 -> bold = true;
                case 2 -> dim = true;
                case 3 -> italic = true;
                case 4 -> underline = true;
                case 7 -> inverse = true;
                case 9 -> strike = true;
                case 22 -> {
                    bold = false;
                    dim = false;
                }
                case 23 -> italic = false;
                case 24 -> underline = false;
                case 27 -> inverse = false;
                case 29 -> strike = false;
                case 39 -> foreground = AnsiStyle.ColorSpec.DEFAULT;
                case 49 -> background = AnsiStyle.ColorSpec.DEFAULT;
                default -> applyBasicColor(code);
            }
            index++;
        }
    }

    private int applyExtendedColor(String[] parts, int index, boolean foregroundColor) {
        if (index + 1 >= parts.length) {
            return index + 1;
        }
        int mode = parseCode(parts[index + 1]);
        if (mode == 5 && index + 2 < parts.length) {
            int colorIndex = parseCode(parts[index + 2]);
            if (colorIndex >= 0) {
                setColor(foregroundColor, AnsiStyle.ColorSpec.palette(Math.min(colorIndex, 255)));
            }
            return index + 3;
        }
        if (mode == 2 && index + 4 < parts.length) {
            int red = parseCode(parts[index + 2]);
            int green = parseCode(parts[index + 3]);
            int blue = parseCode(parts[index + 4]);
            if (red >= 0 && green >= 0 && blue >= 0) {
                setColor(foregroundColor, AnsiStyle.ColorSpec.rgb(
                        Math.min(red, 255), Math.min(green, 255), Math.min(blue, 255)));
            }
            return index + 5;
        }
        return index + 1;
    }

    private void applyBasicColor(int code) {
        if (code >= 30 && code <= 37) {
            foreground = AnsiStyle.ColorSpec.palette(code - 30);
        } else if (code >= 40 && code <= 47) {
            background = AnsiStyle.ColorSpec.palette(code - 40);
        } else if (code >= 90 && code <= 97) {
            foreground = AnsiStyle.ColorSpec.palette(8 + code - 90);
        } else if (code >= 100 && code <= 107) {
            background = AnsiStyle.ColorSpec.palette(8 + code - 100);
        }
    }

    private void setColor(boolean foregroundColor, AnsiStyle.ColorSpec color) {
        if (foregroundColor) {
            foreground = color;
        } else {
            background = color;
        }
    }

    private int parseCode(String value) {
        if (value.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
