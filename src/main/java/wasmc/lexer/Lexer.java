package wasmc.lexer;

import static wasmc.lexer.TokenType.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import wasmc.Diagnostic;

/** Turns source text into tokens. Use one Lexer per source file. */
public class Lexer {

    private static final Map<String, TokenType> KEYWORDS = Map.of(
            "int", INT, "double", DOUBLE, "void", VOID, "if", IF, "else", ELSE,
            "while", WHILE, "for", FOR, "break", BREAK, "continue", CONTINUE,
            "return", RETURN);

    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private final List<Diagnostic> errors = new ArrayList<>();

    private int pos = 0;       // index of the next character
    private int line = 1;
    private int column = 1;
    private boolean lineHasToken = false;

    // where the current token started
    private int startPos;
    private int startLine;
    private int startColumn;

    public Lexer(String source) {
        // Some Windows editors put an invisible mark at the start of a file.
        this.source = source.startsWith("\uFEFF") ? source.substring(1) : source;
    }

    public List<Diagnostic> errors() {
        return errors;
    }

    /** Reads the whole file. The last token is always EOF. */
    public List<Token> tokenize() {
        while (true) {
            skipSpaceAndComments();
            markStart();
            if (atEnd()) {
                break;
            }
            lineHasToken = true;
            char c = advance();
            if (isLetter(c)) {
                word();
            } else if (isDigit(c)) {
                number();
            } else if (c == '"') {
                string();
            } else {
                symbol(c);
            }
        }
        tokens.add(new Token(EOF, "", line, column));
        return tokens;
    }

    private void skipSpaceAndComments() {
        while (!atEnd()) {
            char c = peek(0);
            if (Character.isWhitespace(c)) {
                advance();
            } else if (c == '/' && peek(1) == '/' || c == '#' && !lineHasToken) {
                while (!atEnd() && peek(0) != '\n') {
                    advance();
                }
            } else if (c == '/' && peek(1) == '*') {
                markStart();
                advance();
                advance();
                while (!atEnd() && !(peek(0) == '*' && peek(1) == '/')) {
                    advance();
                }
                if (atEnd()) {
                    error("comment is never closed");
                } else {
                    advance();
                    advance();
                }
            } else {
                return;
            }
        }
    }

    private void word() {
        while (isLetter(peek(0)) || isDigit(peek(0))) {
            advance();
        }
        add(KEYWORDS.getOrDefault(lexeme(), IDENT));
    }

    private void number() {
        TokenType type = INT_LIT;
        digits();
        if (peek(0) == '.' && isDigit(peek(1))) {
            type = DOUBLE_LIT;
            advance();
            digits();
        }
        boolean signed = (peek(1) == '+' || peek(1) == '-') && isDigit(peek(2));
        if ((peek(0) == 'e' || peek(0) == 'E') && (isDigit(peek(1)) || signed)) {
            type = DOUBLE_LIT;
            advance();
            advance();
            digits();
        }
        if (isLetter(peek(0)) || peek(0) == '.') {
            while (isLetter(peek(0)) || isDigit(peek(0)) || peek(0) == '.') {
                advance();
            }
            error("invalid number '" + lexeme() + "'");
        } else if (type == INT_LIT && !fitsInInt(lexeme())) {
            error("integer " + lexeme() + " is too large");
        }
        add(type); // still add it, so the parser does not report a second error
    }

    private void digits() {
        while (isDigit(peek(0))) {
            advance();
        }
    }

    private static boolean fitsInInt(String text) {
        try {
            Integer.parseInt(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void string() {
        StringBuilder value = new StringBuilder();
        while (!atEnd() && peek(0) != '"' && peek(0) != '\n') {
            int escapeColumn = column;
            char c = advance();
            if (c != '\\' || atEnd() || peek(0) == '\n') {
                value.append(c);
                continue;
            }
            char next = advance();
            switch (next) {
                case 'n' -> value.append('\n');
                case 't' -> value.append('\t');
                case '\\', '"' -> value.append(next);
                default -> errors.add(new Diagnostic(line, escapeColumn,
                        "unknown escape '\\" + next + "'"));
            }
        }
        if (peek(0) == '"') {
            advance();
        } else {
            error("string is never closed");
        }
        tokens.add(new Token(STRING_LIT, value.toString(), startLine, startColumn));
    }

    private void symbol(char c) {
        switch (c) {
            case '(' -> add(LPAREN);
            case ')' -> add(RPAREN);
            case '{' -> add(LBRACE);
            case '}' -> add(RBRACE);
            case '[' -> add(LBRACKET);
            case ']' -> add(RBRACKET);
            case ',' -> add(COMMA);
            case ';' -> add(SEMICOLON);
            case '+' -> add(match('+') ? INCREMENT : match('=') ? PLUS_ASSIGN : PLUS);
            case '-' -> add(match('-') ? DECREMENT : match('=') ? MINUS_ASSIGN : MINUS);
            case '*' -> add(match('=') ? STAR_ASSIGN : STAR);
            case '/' -> add(match('=') ? SLASH_ASSIGN : SLASH);
            case '%' -> add(match('=') ? PERCENT_ASSIGN : PERCENT);
            case '=' -> add(match('=') ? EQ : ASSIGN);
            case '!' -> add(match('=') ? NE : NOT);
            case '<' -> add(match('=') ? LE : LT);
            case '>' -> add(match('=') ? GE : GT);
            case '&' -> {
                if (match('&')) add(AND);
                else error("expected '&&'");
            }
            case '|' -> {
                if (match('|')) add(OR);
                else error("expected '||'");
            }
            default -> error("unexpected character '" + c + "'");
        }
    }

    // ---- small helpers ----

    private boolean atEnd() {
        return pos >= source.length();
    }

    /** Looks ahead without consuming. Returns '\0' past the end. */
    private char peek(int offset) {
        return pos + offset < source.length() ? source.charAt(pos + offset) : '\0';
    }

    /** Consumes one character and updates line and column. */
    private char advance() {
        char c = source.charAt(pos++);
        if (c == '\n') {
            line++;
            column = 1;
            lineHasToken = false;
        } else {
            column++;
        }
        return c;
    }

    private boolean match(char expected) {
        if (peek(0) != expected) {
            return false;
        }
        advance();
        return true;
    }

    private void markStart() {
        startPos = pos;
        startLine = line;
        startColumn = column;
    }

    private String lexeme() {
        return source.substring(startPos, pos);
    }

    private void add(TokenType type) {
        tokens.add(new Token(type, lexeme(), startLine, startColumn));
    }

    private void error(String message) {
        errors.add(new Diagnostic(startLine, startColumn, message));
    }

    private static boolean isLetter(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_';
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
}
