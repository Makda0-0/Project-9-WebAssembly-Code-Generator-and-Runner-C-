package wasmc.lexer;

/** Every kind of token in the language. */
public enum TokenType {
    // keywords
    INT, DOUBLE, VOID, IF, ELSE, WHILE, FOR, BREAK, CONTINUE, RETURN,
    // names and literals
    IDENT, INT_LIT, DOUBLE_LIT, STRING_LIT,
    // operators
    PLUS, MINUS, STAR, SLASH, PERCENT,
    ASSIGN, PLUS_ASSIGN, MINUS_ASSIGN, STAR_ASSIGN, SLASH_ASSIGN, PERCENT_ASSIGN,
    INCREMENT, DECREMENT,
    EQ, NE, LT, LE, GT, GE, AND, OR, NOT,
    // punctuation
    LPAREN, RPAREN, LBRACE, RBRACE, LBRACKET, RBRACKET, COMMA, SEMICOLON,
    // end of file
    EOF
}
