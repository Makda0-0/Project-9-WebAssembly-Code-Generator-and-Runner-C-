package wasmc.ast;

/** One method per node class. R is what a visit returns. */
public interface Visitor<R> {
    R visit(Ast.Program node);
    R visit(Ast.Function node);
    R visit(Ast.Param node);
    R visit(Ast.VarDecl node);
    R visit(Ast.Block node);
    R visit(Ast.Assign node);
    R visit(Ast.CallStmt node);
    R visit(Ast.If node);
    R visit(Ast.While node);
    R visit(Ast.For node);
    R visit(Ast.Break node);
    R visit(Ast.Continue node);
    R visit(Ast.Return node);
    R visit(Ast.IntLit node);
    R visit(Ast.DoubleLit node);
    R visit(Ast.StringLit node);
    R visit(Ast.Var node);
    R visit(Ast.Index node);
    R visit(Ast.Call node);
    R visit(Ast.Unary node);
    R visit(Ast.Binary node);
}
