
package wasmc.semantic;

import wasmc.ast.Ast;
import wasmc.ast.Visitor;
import wasmc.Diagnostic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SemanticAnalyzer implements Visitor<Ast.Type> {

    private final SymbolTable symbolTable;
    private final TypeChecker typeChecker;
    private final List<Diagnostic> diagnostics;

    private Ast.Type currentReturnType;
    private int loopDepth;

    public SemanticAnalyzer() {
        symbolTable = new SymbolTable();
        typeChecker = new TypeChecker();
        diagnostics = new ArrayList<>();

        addBuiltin("print_int", Ast.Type.INT);
        addBuiltin("print_double", Ast.Type.DOUBLE);
        addStringBuiltin();
    }

    private void addStringBuiltin() {
        List<Ast.Type> parameterTypes = new ArrayList<>();
        parameterTypes.add(Ast.Type.VOID);

        List<Boolean> parameterArrays = new ArrayList<>();
        parameterArrays.add(false);

        Symbol symbol = new Symbol(
                "print_string",
                Symbol.Kind.BUILTIN_FUNCTION,
                Ast.Type.VOID,
                Symbol.Storage.NONE,
                false,
                null,
                parameterTypes,
                parameterArrays,
                1,
                1
        );

        symbolTable.define(symbol);
    }

    private void addBuiltin(String name, Ast.Type parameterType) {
        List<Ast.Type> parameterTypes = new ArrayList<>();
        parameterTypes.add(parameterType);

        List<Boolean> parameterArrays = new ArrayList<>();
        parameterArrays.add(false);

        Symbol symbol = new Symbol(
                name,
                Symbol.Kind.BUILTIN_FUNCTION,
                Ast.Type.VOID,
                Symbol.Storage.NONE,
                false,
                null,
                parameterTypes,
                parameterArrays,
                1,
                1
        );

        symbolTable.define(symbol);
    }

    public List<Diagnostic> analyze(Ast.Program program) {
        diagnostics.clear();

        if (program == null) {
            return getDiagnostics();
        }

        for (Ast.Decl declaration : program.decls()) {
            if (declaration instanceof Ast.VarDecl) {
                Ast.VarDecl variable = (Ast.VarDecl) declaration;
                declareGlobalVariable(variable);
            } else if (declaration instanceof Ast.Function) {
                Ast.Function function = (Ast.Function) declaration;
                declareFunction(function);
            }
        }

        for (Ast.Decl declaration : program.decls()) {
            if (declaration instanceof Ast.VarDecl) {
                Ast.VarDecl variable = (Ast.VarDecl) declaration;

                if (variable.init() != null) {
                    Ast.Type valueType = variable.init().accept(this);

                    if (valueType != null) {
                        checkAssignment(
                                variable.type(),
                                valueType,
                                variable.line(),
                                variable.column()
                        );
                    }
                }
            } else if (declaration instanceof Ast.Function) {
                declaration.accept(this);
            }
        }

        return getDiagnostics();
    }

    private void declareGlobalVariable(Ast.VarDecl variable) {
        if (variable.type() == Ast.Type.VOID) {
            error(variable, "Variable cannot have void type.");
            return;
        }

        if (variable.arraySize() != null && variable.arraySize() <= 0) {
            error(variable, "Array size must be greater than zero.");
            return;
        }

        Symbol symbol = new Symbol(
                variable.name(),
                Symbol.Kind.VARIABLE,
                variable.type(),
                Symbol.Storage.GLOBAL,
                variable.arraySize() != null,
                variable.arraySize(),
                Collections.emptyList(),
                Collections.emptyList(),
                variable.line(),
                variable.column()
        );

        if (!symbolTable.define(symbol)) {
            error(variable, "Duplicate global declaration: " + variable.name());
        }
    }

    private void declareFunction(Ast.Function function) {
        List<Ast.Type> parameterTypes = new ArrayList<>();
        List<Boolean> parameterArrays = new ArrayList<>();

        for (Ast.Param parameter : function.params()) {
            parameterTypes.add(parameter.type());
            parameterArrays.add(parameter.isArray());
        }

        Symbol symbol = new Symbol(
                function.name(),
                Symbol.Kind.FUNCTION,
                function.returnType(),
                Symbol.Storage.NONE,
                false,
                null,
                parameterTypes,
                parameterArrays,
                function.line(),
                function.column()
        );

        if (!symbolTable.define(symbol)) {
            error(function, "Duplicate function declaration: " + function.name());
        }
    }

    private void error(Ast.Node node, String message) {
        diagnostics.add(
                new Diagnostic(node.line(), node.column(), message)
        );
    }

    private void error(int line, int column, String message) {
        diagnostics.add(new Diagnostic(line, column, message));
    }

    private void checkAssignment(
            Ast.Type target,
            Ast.Type source,
            int line,
            int column) {

        try {
            typeChecker.checkAssignment(target, source);
        } catch (IllegalArgumentException exception) {
            error(line, column, exception.getMessage());
        }
    }

    private Ast.Type checkBinary(
            Ast.BinaryOp operator,
            Ast.Type left,
            Ast.Type right,
            int line,
            int column) {

        try {
            return typeChecker.checkBinary(operator, left, right);
        } catch (IllegalArgumentException exception) {
            error(line, column, exception.getMessage());
            return Ast.Type.INT;
        }
    }

    private Symbol findVariable(String name, Ast.Node node) {
        Symbol symbol = symbolTable.lookup(name);

        if (symbol == null) {
            error(node, "Undeclared variable: " + name);
            return null;
        }

        if (!symbol.isVariable()) {
            error(node, name + " is not a variable.");
            return null;
        }

        return symbol;
    }

    @Override
    public Ast.Type visit(Ast.Program node) {
        analyze(node);
        return null;
    }

    @Override
    public Ast.Type visit(Ast.Function node) {
        Symbol functionSymbol = symbolTable.lookupGlobal(node.name());

        if (functionSymbol == null ||
                functionSymbol.getKind() != Symbol.Kind.FUNCTION) {
            return null;
        }

        Ast.Type previousReturnType = currentReturnType;
        currentReturnType = node.returnType();

        symbolTable.enterScope("function_" + node.name());

        for (Ast.Param parameter : node.params()) {
            parameter.accept(this);
        }

        for (Ast.Stmt statement : node.body().statements()) {
            statement.accept(this);
        }

        symbolTable.exitScope();
        currentReturnType = previousReturnType;

        return null;
    }

    @Override
    public Ast.Type visit(Ast.Param node) {
        if (node.type() == Ast.Type.VOID) {
            error(node, "Parameter cannot have void type.");
            return null;
        }

        Symbol symbol = new Symbol(
                node.name(),
                Symbol.Kind.PARAMETER,
                node.type(),
                Symbol.Storage.PARAMETER,
                node.isArray(),
                null,
                Collections.emptyList(),
                Collections.emptyList(),
                node.line(),
                node.column()
        );

        if (!symbolTable.define(symbol)) {
            error(node, "Duplicate parameter: " + node.name());
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.VarDecl node) {
        if (node.type() == Ast.Type.VOID) {
            error(node, "Variable cannot have void type.");
            return null;
        }

        if (node.arraySize() != null && node.arraySize() <= 0) {
            error(node, "Array size must be greater than zero.");
            return null;
        }

        if (symbolTable.getCurrentScope() != symbolTable.getGlobalScope()) {
            Symbol symbol = new Symbol(
                    node.name(),
                    Symbol.Kind.VARIABLE,
                    node.type(),
                    Symbol.Storage.LOCAL,
                    node.arraySize() != null,
                    node.arraySize(),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    node.line(),
                    node.column()
            );

            if (!symbolTable.define(symbol)) {
                error(node, "Variable already declared in this scope: " + node.name());
                return null;
            }
        }

        if (node.init() != null) {
            Ast.Type valueType = node.init().accept(this);

            if (valueType != null) {
                checkAssignment(
                        node.type(),
                        valueType,
                        node.line(),
                        node.column()
                );
            }
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.Block node) {
        symbolTable.enterScope("block");

        for (Ast.Stmt statement : node.statements()) {
            statement.accept(this);
        }

        symbolTable.exitScope();
        return null;
    }

    @Override
    public Ast.Type visit(Ast.Assign node) {
        Ast.Type targetType = null;

        if (node.target() instanceof Ast.Var) {
            Ast.Var variable = (Ast.Var) node.target();
            Symbol symbol = findVariable(variable.name(), variable);

            if (symbol != null) {
                if (symbol.isArray()) {
                    error(variable, "Cannot assign directly to an array.");
                } else {
                    targetType = symbol.getType();
                }
            }
        } else if (node.target() instanceof Ast.Index) {
            targetType = node.target().accept(this);
        } else {
            error(node, "Invalid assignment target.");
        }

        Ast.Type valueType = node.value().accept(this);

        if (targetType != null && valueType != null) {
            checkAssignment(
                    targetType,
                    valueType,
                    node.line(),
                    node.column()
            );
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.CallStmt node) {
        node.call().accept(this);
        return null;
    }

    @Override
    public Ast.Type visit(Ast.If node) {
        Ast.Type conditionType = node.condition().accept(this);

        if (conditionType != null) {
            try {
                typeChecker.checkCondition(conditionType);
            } catch (IllegalArgumentException exception) {
                error(node, exception.getMessage());
            }
        }

        node.thenBranch().accept(this);

        if (node.elseBranch() != null) {
            node.elseBranch().accept(this);
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.While node) {
        Ast.Type conditionType = node.condition().accept(this);

        if (conditionType != null) {
            try {
                typeChecker.checkCondition(conditionType);
            } catch (IllegalArgumentException exception) {
                error(node, exception.getMessage());
            }
        }

        loopDepth++;
        node.body().accept(this);
        loopDepth--;

        return null;
    }

    @Override
    public Ast.Type visit(Ast.For node) {
        symbolTable.enterScope("for");

        for (Ast.Stmt statement : node.init()) {
            statement.accept(this);
        }

        if (node.condition() != null) {
            Ast.Type conditionType = node.condition().accept(this);

            if (conditionType != null) {
                try {
                    typeChecker.checkCondition(conditionType);
                } catch (IllegalArgumentException exception) {
                    error(node, exception.getMessage());
                }
            }
        }

        loopDepth++;

        node.body().accept(this);

        if (node.update() != null) {
            node.update().accept(this);
        }

        loopDepth--;

        symbolTable.exitScope();
        return null;
    }

    @Override
    public Ast.Type visit(Ast.Break node) {
        if (loopDepth == 0) {
            error(node, "Break statement must be inside a loop.");
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.Continue node) {
        if (loopDepth == 0) {
            error(node, "Continue statement must be inside a loop.");
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.Return node) {
        if (currentReturnType == null) {
            error(node, "Return statement outside a function.");
            return null;
        }

        Ast.Type actualType = null;

        if (node.value() != null) {
            actualType = node.value().accept(this);
        }

        try {
            typeChecker.checkReturn(currentReturnType, actualType);
        } catch (IllegalArgumentException exception) {
            error(node, exception.getMessage());
        }

        return null;
    }

    @Override
    public Ast.Type visit(Ast.IntLit node) {
        return Ast.Type.INT;
    }

    @Override
    public Ast.Type visit(Ast.DoubleLit node) {
        return Ast.Type.DOUBLE;
    }

    @Override
    public Ast.Type visit(Ast.StringLit node) {
        return null;
    }

    @Override
    public Ast.Type visit(Ast.Var node) {
        Symbol symbol = findVariable(node.name(), node);

        if (symbol == null) {
            return null;
        }

        if (symbol.isArray()) {
            error(node, "Array requires an index.");
            return null;
        }

        return symbol.getType();
    }

    @Override
    public Ast.Type visit(Ast.Index node) {
        Symbol symbol = findVariable(node.array(), node);

        Ast.Type indexType = node.index().accept(this);

        if (indexType != null && indexType != Ast.Type.INT) {
            error(node, "Array index must have integer type.");
        }

        if (symbol == null) {
            return null;
        }

        if (!symbol.isArray()) {
            error(node, node.array() + " is not an array.");
            return null;
        }

        return symbol.getType();
    }

    @Override
    public Ast.Type visit(Ast.Call node) {
        Symbol function = symbolTable.lookup(node.name());

        if (function == null || !function.isFunction()) {
            error(node, "Undeclared function: " + node.name());

            for (Ast.Expr argument : node.args()) {
                argument.accept(this);
            }

            return null;
        }

        if (node.name().equals("print_string")) {
            if (node.args().size() != 1) {
                error(node, "print_string expects exactly one string argument.");
                return Ast.Type.VOID;
            }

            if (!(node.args().get(0) instanceof Ast.StringLit)) {
                error(node, "print_string requires a string literal.");
                return Ast.Type.VOID;
            }

            return Ast.Type.VOID;
        }

        List<Ast.Type> parameterTypes = function.getParameterTypes();
        List<Boolean> parameterArrays = function.getParameterArrays();

        if (node.args().size() != parameterTypes.size()) {
            error(
                    node,
                    "Function " + node.name() + " expects " +
                            parameterTypes.size() + " arguments but received " +
                            node.args().size() + "."
            );
        }

        int count = Math.min(node.args().size(), parameterTypes.size());

        for (int i = 0; i < node.args().size(); i++) {
            Ast.Expr argument = node.args().get(i);

            if (i >= count) {
                argument.accept(this);
                continue;
            }

            if (argument instanceof Ast.StringLit) {
                error(argument, "String argument is only valid for print_string.");
                continue;
            }

            if (parameterArrays.get(i)) {
                if (!(argument instanceof Ast.Var)) {
                    error(argument, "Array argument must be an array variable.");
                    argument.accept(this);
                    continue;
                }

                Ast.Var variable = (Ast.Var) argument;
                Symbol arraySymbol = symbolTable.lookup(variable.name());

                if (arraySymbol == null || !arraySymbol.isArray()) {
                    error(argument, "Expected an array argument.");
                } else if (arraySymbol.getType() != parameterTypes.get(i)) {
                    error(argument, "Array argument has an incompatible type.");
                }
            } else {
                Ast.Type argumentType = argument.accept(this);

                if (argumentType != null) {
                    checkAssignment(
                            parameterTypes.get(i),
                            argumentType,
                            argument.line(),
                            argument.column()
                    );
                }
            }
        }

        return function.getType();
    }

    @Override
    public Ast.Type visit(Ast.Unary node) {
        Ast.Type operandType = node.operand().accept(this);

        if (operandType == null) {
            return null;
        }

        try {
            return typeChecker.checkUnary(node.op(), operandType);
        } catch (IllegalArgumentException exception) {
            error(node, exception.getMessage());
            return null;
        }
    }

    @Override
    public Ast.Type visit(Ast.Binary node) {
        Ast.Type leftType = node.left().accept(this);
        Ast.Type rightType = node.right().accept(this);

        if (leftType == null || rightType == null) {
            return null;
        }

        return checkBinary(
                node.op(),
                leftType,
                rightType,
                node.line(),
                node.column()
        );
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public List<Diagnostic> getDiagnostics() {
        return Collections.unmodifiableList(diagnostics);
    }

    public boolean hasErrors() {
        return !diagnostics.isEmpty();
    }
}
