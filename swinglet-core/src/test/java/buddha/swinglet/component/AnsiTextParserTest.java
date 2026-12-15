package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnsiTextParserTest {

    private final AnsiTextParser parser = new AnsiTextParser();

    @Test
    void parsesPlainTextAndNewlines() {
        List<AnsiTextParser.Token> tokens = parser.parse("hello\nworld");

        assertEquals(3, tokens.size());
        assertEquals(AnsiTextParser.TokenKind.TEXT, tokens.get(0).kind());
        assertEquals("hello", tokens.get(0).text());
        assertEquals(AnsiTextParser.TokenKind.NEWLINE, tokens.get(1).kind());
        assertEquals("world", tokens.get(2).text());
        assertEquals(AnsiStyle.EMPTY, tokens.get(0).style());
    }

    @Test
    void handlesCarriageReturnAndSplitCrlf() {
        List<AnsiTextParser.Token> first = parser.parse("10%\r");
        assertEquals(1, first.size());
        assertEquals(AnsiTextParser.TokenKind.TEXT, first.get(0).kind());

        List<AnsiTextParser.Token> overwritten = parser.parse("20%");
        assertEquals(AnsiTextParser.TokenKind.CARRIAGE_RETURN, overwritten.get(0).kind());
        assertEquals("20%", overwritten.get(1).text());

        parser.parse("done\r");
        List<AnsiTextParser.Token> newline = parser.parse("\nnext");
        assertEquals(AnsiTextParser.TokenKind.NEWLINE, newline.get(0).kind());
        assertEquals("next", newline.get(1).text());
    }

    @Test
    void tracksSgrStyleAcrossChunks() {
        List<AnsiTextParser.Token> first = parser.parse("\u001B[1;31mred");
        List<AnsiTextParser.Token> tokens = parser.parse(" still red\u001B[0m normal");

        assertEquals("red", first.get(0).text());
        assertEquals(" still red", tokens.get(0).text());
        AnsiStyle red = first.get(0).style();
        assertTrue(red.bold());
        assertEquals(AnsiStyle.ColorSpec.palette(1), red.fg());
        assertEquals(red, tokens.get(0).style());

        assertEquals(" normal", tokens.get(1).text());
        assertEquals(AnsiStyle.EMPTY, tokens.get(1).style());
    }

    @Test
    void parsesExtendedAndResetCodes() {
        List<AnsiTextParser.Token> indexed = parser.parse("\u001B[38;5;196mX");
        assertEquals(AnsiStyle.ColorSpec.palette(196), indexed.get(0).style().fg());

        List<AnsiTextParser.Token> rgb = parser.parse("\u001B[48;2;1;2;3mY");
        assertEquals(AnsiStyle.ColorSpec.rgb(1, 2, 3), rgb.get(0).style().bg());

        List<AnsiTextParser.Token> flags = parser.parse(
                "\u001B[3;4;7;9mZ\u001B[23;24;27;29;22mW");
        assertTrue(flags.get(0).style().italic());
        assertTrue(flags.get(0).style().underline());
        assertTrue(flags.get(0).style().inverse());
        assertTrue(flags.get(0).style().strike());
        AnsiStyle cleared = flags.get(1).style();
        assertFalse(cleared.italic());
        assertFalse(cleared.underline());
        assertFalse(cleared.inverse());
        assertFalse(cleared.strike());
        assertFalse(cleared.bold());
    }

    @Test
    void stripsControlSequencesAndControlCharacters() {
        List<AnsiTextParser.Token> tokens = parser.parse(
                "\u001B[2Kabc\u001B]0;window title\u0007def\u0001\tghi\u007F");
        String text = tokens.stream()
                .filter(token -> token.kind() == AnsiTextParser.TokenKind.TEXT)
                .map(AnsiTextParser.Token::text)
                .reduce("", String::concat);

        assertEquals("abcdef\tghi", text);
        assertFalse(text.contains("\u001B"));
    }

    @Test
    void waitsForIncompleteSequencesAndDropsOverlongOnes() {
        assertTrue(parser.parse("\u001B[31").isEmpty());
        List<AnsiTextParser.Token> completed = parser.parse("mX");
        assertEquals("X", completed.get(0).text());
        assertEquals(AnsiStyle.ColorSpec.palette(1), completed.get(0).style().fg());

        parser.reset();
        StringBuilder overlong = new StringBuilder("\u001B[");
        overlong.append("1".repeat(300)).append("mY");
        List<AnsiTextParser.Token> tokens = parser.parse(overlong.toString());
        assertEquals(1, tokens.size());
        assertEquals("Y", tokens.get(0).text());
        assertEquals(AnsiStyle.EMPTY, tokens.get(0).style());
    }

    @Test
    void resetClearsPendingStyleAndCarriageReturn() {
        parser.parse("\u001B[31mred\r");
        parser.reset();

        List<AnsiTextParser.Token> tokens = parser.parse("\nok");
        assertEquals(AnsiTextParser.TokenKind.NEWLINE, tokens.get(0).kind());
        assertEquals("ok", tokens.get(1).text());
        assertEquals(AnsiStyle.EMPTY, tokens.get(1).style());
    }
}
