package wasmc.ast;

import java.util.List;

/**
 * All AST node classes. Every node remembers its line and column.
 * "null" is used only where a comment says a part is optional.
 */
public final class Ast {

    private Ast() {
    }

    public enum Type { INT, DOUBLE, VOID }

    public enum BinaryOp {
        ADD("+"), SUB("-"), MUL("*"), DIV("/"), MOD("%"),
        EQ("=="), NE("!="), LT("<"), LE("<="), GT(">"), GE(">="),
        AND("&&"), OR("||");

        public final String symbol;

        BinaryOp(String symbol) {
            this.symbol = symbol;
        }
    }

    public enum UnaryOp {
        NEG("-"), NOT("!");

        public final String symbol;

        UnaryOp(String symbol) {
            this.symbol = symbol;
        }
    }

    public interface Node {
        int line();
        int column();
        <R> R accept(Visitor<R> visitor);
    }

    /** A function or a global variable. */
    public interface Decl extends Node {
    }

    public interface Stmt extends Node {
    }

    public interface Expr extends Node {
    }

    // ---- top level ----

    public record Program(int line, int column, List<Decl> decls) implements Node {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Function(int line, int column, Type returnType, String name,
            List<Param> params, Block body) implements Decl {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Param(int line, int column, Type type, String name,
            boolean isArray) implements Node {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    // ---- statements ----

    /** A global or local variable. arraySize and init are optional. */
    public record VarDecl(int line, int column, Type type, String name,
            Integer arraySize, Expr init) implements Decl, Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Block(int line, int column, List<Stmt> statements) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    /** target is a Var or an Index. x += 1 and x++ are stored as x = x + 1. */
    public record Assign(int line, int column, Expr target, Expr value) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    /** A function call used as a statement; its result is thrown away. */
    public record CallStmt(int line, int column, Call call) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    /** elseBranch is optional. */
    public record If(int line, int column, Expr condition, Stmt thenBranch,
            Stmt elseBranch) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record While(int line, int column, Expr condition, Stmt body) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    /**
     * init may be empty; condition and update are optional.
     * Not turned into a While, because "continue" must still run the update.
     */
    public record For(int line, int column, List<Stmt> init, Expr condition,
            Stmt update, Stmt body) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Break(int line, int column) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Continue(int line, int column) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    /** value is optional. */
    public record Return(int line, int column, Expr value) implements Stmt {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    // ---- expressions ----

    public record IntLit(int line, int column, int value) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record DoubleLit(int line, int column, double value) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record StringLit(int line, int column, String value) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Var(int line, int column, String name) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Index(int line, int column, String array, Expr index) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Call(int line, int column, String name, List<Expr> args) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Unary(int line, int column, UnaryOp op, Expr operand) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }

    public record Binary(int line, int column, BinaryOp op, Expr left,
            Expr right) implements Expr {
        public <R> R accept(Visitor<R> v) { return v.visit(this); }
    }
}
