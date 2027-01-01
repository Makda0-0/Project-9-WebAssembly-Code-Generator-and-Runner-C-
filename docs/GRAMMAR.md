# C++ Subset: Language Specification

## 1. Tokens

| Token | Rule |
|---|---|
| Keywords | `int double void if else while for break continue return` |
| IDENT | letter or `_`, then letters, digits or `_` (not a keyword) |
| INT_LIT | `42` |
| DOUBLE_LIT | `3.14`, `2e5`, `1.5e-3` (digits needed on both sides of `.`) |
| STRING_LIT | `"text"`, with escapes `\n \t \\ \"`; cannot span lines |
| Operators | `+ - * / % = += -= *= /= %= ++ -- == != < <= > >= && \|\| !` |
| Punctuation | `( ) { } [ ] , ;` |

Skipped: whitespace, `// comments`, `/* comments */`, and lines starting with `#`.

## 2. Grammar (EBNF)

`{ x }` means zero or more, `[ x ]` means optional, `|` means or.

```ebnf
program      = { topDecl } EOF ;
topDecl      = function | varDecl ;

function     = returnType IDENT "(" [ param { "," param } ] ")" block ;
returnType   = "int" | "double" | "void" ;
param        = type IDENT [ "[" "]" ] ;

varDecl      = type declarator { "," declarator } ";" ;
declarator   = IDENT [ "[" INT_LIT "]" | "=" expr ] ;
type         = "int" | "double" ;

block        = "{" { statement } "}" ;
statement    = block
             | varDecl
             | ifStmt
             | whileStmt
             | forStmt
             | "break" ";"
             | "continue" ";"
             | "return" [ expr ] ";"
             | simpleStmt ";"
             | ";" ;

ifStmt       = "if" "(" expr ")" statement [ "else" statement ] ;
whileStmt    = "while" "(" expr ")" statement ;
forStmt      = "for" "(" [ forInit ] ";" [ expr ] ";" [ simpleStmt ] ")" statement ;
forInit      = type declarator { "," declarator } | simpleStmt ;

simpleStmt   = IDENT assignOp expr
             | IDENT "[" expr "]" "=" expr
             | IDENT ( "++" | "--" )
             | ( "++" | "--" ) IDENT
             | call ;
assignOp     = "=" | "+=" | "-=" | "*=" | "/=" | "%=" ;

call         = IDENT "(" [ argument { "," argument } ] ")" ;
argument     = expr | STRING_LIT ;

expr         = logicalOr ;
logicalOr    = logicalAnd     { "||" logicalAnd } ;
logicalAnd   = equality       { "&&" equality } ;
equality     = relational     { ( "==" | "!=" ) relational } ;
relational   = additive       { ( "<" | "<=" | ">" | ">=" ) additive } ;
additive     = multiplicative { ( "+" | "-" ) multiplicative } ;
multiplicative = unary        { ( "*" | "/" | "%" ) unary } ;
unary        = ( "-" | "+" | "!" ) unary | primary ;
primary      = INT_LIT
             | DOUBLE_LIT
             | IDENT
             | IDENT "[" expr "]"
             | call
             | "(" expr ")" ;
```

## 3. Operator precedence (highest first)

| Level | Operators | Associativity |
|---|---|---|
| 1 | `()` call, `[]` index | left |
| 2 | unary `- + !` | right |
| 3 | `* / %` | left |
| 4 | `+ -` | left |
| 5 | `< <= > >=` | left |
| 6 | `== !=` | left |
| 7 | `&&` | left |
| 8 | `\|\|` | left |

Assignment, `++` and `--` are statements, not expressions.

## 4. Rules the grammar cannot express

- A program needs `int main()`.
- Names are declared before use. Functions may call themselves.
- An `else` belongs to the nearest unmatched `if`.
- `break` and `continue` appear only inside loops.
- Array sizes are positive. Array parameters refer to the caller's array.
- Global initial values are a number, optionally with `-`.
- `int` and `double` convert to each other as in C++. `%` needs two `int`s.
- Comparisons and logical operators give `int` (0 or 1). `&&` and `||` short-circuit.
- `print_int(int)` and `print_string(string literal)` are built in. String literals are allowed only in `print_string`.

## 5. Not supported

Classes, structs, pointers, references, `bool`, `char`, `float`, string variables,
2D arrays, array initializer lists, `do-while`, `switch`, `?:`, casts,
function prototypes, templates, namespaces.

## 6. Example

```cpp
int total = 0;

int fact(int n) {
    if (n <= 1) return 1;
    else return n * fact(n - 1);
}

int main() {
    int a[5];
    for (int i = 0; i < 5; i++) {
        a[i] = fact(i + 1);
        total += a[i];
    }
    print_string("Total: ");
    print_int(total);
    return 0;
}
```