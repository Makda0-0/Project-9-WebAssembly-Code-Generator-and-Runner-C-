package wasmc.lexer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static wasmc.lexer.TokenType.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class LexerTest {

    private static List<TokenType> types(String source) {
        return new Lexer(source).tokenize().stream().map(Token::type).toList();
    }

    private static String firstError(String source) {
        Lexer lexer = new Lexer(source);
        lexer.tokenize();
        return lexer.errors().get(0).toString();
    }

    @Test
    void declaration() {
        assertEquals(List.of(INT, IDENT, ASSIGN, INT_LIT, SEMICOLON, EOF),
                types("int x = 5;"));
    }

    @Test
    void longestOperatorWins() {
        assertEquals(List.of(INCREMENT, PLUS, LE, EQ, ASSIGN, AND, EOF),
                types("+++ <= == = &&"));
    }

    @Test
    void numbers() {
        assertEquals(List.of(INT_LIT, DOUBLE_LIT, DOUBLE_LIT, DOUBLE_LIT, EOF),
                types("42 3.14 2e5 1.5e-3"));
    }

    @Test
    void commentsAndIncludesAreSkipped() {
        assertEquals(List.of(INT, EOF),
                types("#include <iostream>\n// one\n/* two\n three */ int"));
    }

    @Test
    void positionsWithWindowsLineEndings() {
        Token x = new Lexer("int a;\r\n  x = 1;").tokenize().get(3);
        assertEquals("x", x.text());
        assertEquals(2, x.line());
        assertEquals(3, x.column());
    }

    @Test
    void stringEscapes() {
        Token s = new Lexer("\"a\\n\\\"b\"").tokenize().get(0);
        assertEquals("a\n\"b", s.text());
    }

    @Test
    void errorsHavePositions() {
        assertEquals("line 1, column 9: unexpected character '@'", firstError("int x = @;"));
        assertEquals("line 2, column 1: string is never closed", firstError("\n\"abc"));
        assertEquals("line 1, column 1: comment is never closed", firstError("/* abc"));
        assertEquals("line 1, column 1: invalid number '12ab'", firstError("12ab"));
    }

    @Test
    void severalErrorsInOneRun() {
        Lexer lexer = new Lexer("@ $\n & ");
        lexer.tokenize();
        assertEquals(3, lexer.errors().size());
        assertTrue(lexer.errors().get(2).line() == 2);
    }
}
