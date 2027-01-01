package wasmc.lexer;

/**
 * One word of the source program.
 * For STRING_LIT, text is the string's value (no quotes, escapes decoded).
 */
public record Token(TokenType type, String text, int line, int column) {
}
