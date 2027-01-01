package wasmc.ast;

import java.util.List;

/** Prints a tree with two spaces of indentation per level. */
public class AstPrinter implements Visitor<Void> {

    private final StringBuilder out = new StringBuilder();
    private int depth = 0;

    public static String print(Ast.Node node) {
        AstPrinter printer = new AstPrinter();
        node.accept(printer);
        return printer.out.toString();
    }

    /** Writes one line for this node, then its children one level deeper. */
    private Void node(String label, Ast.Node... children) {
        out.append("  ".repeat(depth)).append(label).append('\n');
        depth++;
        for (Ast.Node child : children) {
            if (child != null) {
                child.accept(this);
            }
        }
        depth--;
        return null;
    }

    private Void list(String label, List<? extends Ast.Node> children) {
        return node(label, children.toArray(Ast.Node[]::new));
    }

    private static String lower(Ast.Type type) {
        return type.name().toLowerCase(java.util.Locale.ROOT);
    }

    @Override public Void visit(Ast.Program n) {
        return list("Program", n.decls());
    }

    @Override public Void visit(Ast.Function n) {
        node("Function " + lower(n.returnType()) + " " + n.name());
        depth++;
        n.params().forEach(p -> p.accept(this));
        n.body().accept(this);
        depth--;
        return null;
    }

    @Override public Void visit(Ast.Param n) {
        return node("Param " + lower(n.type()) + " " + n.name() + (n.isArray() ? "[]" : ""));
    }

    @Override public Void visit(Ast.VarDecl n) {
        String size = n.arraySize() == null ? "" : "[" + n.arraySize() + "]";
        return node("VarDecl " + lower(n.type()) + " " + n.name() + size, n.init());
    }

    @Override public Void visit(Ast.Block n) {
        return list("Block", n.statements());
    }

    @Override public Void visit(Ast.Assign n) {
        return node("Assign", n.target(), n.value());
    }

    @Override public Void visit(Ast.CallStmt n) {
        return n.call().accept(this);
    }

    @Override public Void visit(Ast.If n) {
        return node("If", n.condition(), n.thenBranch(), n.elseBranch());
    }

    @Override public Void visit(Ast.While n) {
        return node("While", n.condition(), n.body());
    }

    @Override public Void visit(Ast.For n) {
        node("For");
        depth++;
        list("Init", n.init());
        node("Condition", n.condition());
        node("Update", n.update());
        n.body().accept(this);
        depth--;
        return null;
    }

    @Override public Void visit(Ast.Break n) {
        return node("Break");
    }

    @Override public Void visit(Ast.Continue n) {
        return node("Continue");
    }

    @Override public Void visit(Ast.Return n) {
        return node("Return", n.value());
    }

    @Override public Void visit(Ast.IntLit n) {
        return node("Int " + n.value());
    }

    @Override public Void visit(Ast.DoubleLit n) {
        return node("Double " + n.value());
    }

    @Override public Void visit(Ast.StringLit n) {
        String shown = n.value().replace("\\", "\\\\").replace("\n", "\\n")
                .replace("\t", "\\t").replace("\"", "\\\"");
        return node("String \"" + shown + "\"");
    }

    @Override public Void visit(Ast.Var n) {
        return node("Var " + n.name());
    }

    @Override public Void visit(Ast.Index n) {
        return node("Index " + n.array(), n.index());
    }

    @Override public Void visit(Ast.Call n) {
        return list("Call " + n.name(), n.args());
    }

    @Override public Void visit(Ast.Unary n) {
        return node("Unary " + n.op().symbol, n.operand());
    }

    @Override public Void visit(Ast.Binary n) {
        return node("Binary " + n.op().symbol, n.left(), n.right());
    }
}
