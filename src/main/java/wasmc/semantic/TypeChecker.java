package wasmc.semantic;

import wasmc.ast.Ast;

public class TypeChecker {

    public boolean isNumeric(Ast.Type type) {
        return type == Ast.Type.INT ||
                type == Ast.Type.DOUBLE;
    }

    public boolean canAssign(Ast.Type target, Ast.Type source) {
        if (target == source) {
            return true;
        }

        return isNumeric(target) && isNumeric(source);
    }

    public Ast.Type commonType(Ast.Type first, Ast.Type second) {
        if (!isNumeric(first) || !isNumeric(second)) {
            throw new IllegalArgumentException(
                    "Incompatible numeric types."
            );
        }

        if (first == Ast.Type.DOUBLE ||
                second == Ast.Type.DOUBLE) {
            return Ast.Type.DOUBLE;
        }

        return Ast.Type.INT;
    }

    public Ast.Type checkBinary(
            Ast.BinaryOp op,
            Ast.Type left,
            Ast.Type right) {

        switch (op) {

            case ADD:
            case SUB:
            case MUL:
            case DIV:
                return commonType(left, right);

            case MOD:
                if (left == Ast.Type.INT &&
                        right == Ast.Type.INT) {
                    return Ast.Type.INT;
                }

                throw new IllegalArgumentException(
                        "Modulo requires two integer operands."
                );

            case EQ:
            case NE:
            case LT:
            case LE:
            case GT:
            case GE:
                commonType(left, right);
                return Ast.Type.INT;

            case AND:
            case OR:
                if (left == Ast.Type.INT &&
                        right == Ast.Type.INT) {
                    return Ast.Type.INT;
                }

                throw new IllegalArgumentException(
                        "Logical operations require integer operands."
                );

            default:
                throw new IllegalArgumentException(
                        "Unsupported binary operator: " + op
                );
        }
    }

    public Ast.Type checkUnary(
            Ast.UnaryOp op,
            Ast.Type operand) {

        switch (op) {

            case NEG:
                if (isNumeric(operand)) {
                    return operand;
                }

                throw new IllegalArgumentException(
                        "Unary minus requires a numeric operand."
                );

            case NOT:
                if (operand == Ast.Type.INT) {
                    return Ast.Type.INT;
                }

                throw new IllegalArgumentException(
                        "Logical NOT requires an integer operand."
                );

            default:
                throw new IllegalArgumentException(
                        "Unsupported unary operator: " + op
                );
        }
    }

    public void checkCondition(Ast.Type condition) {
        if (condition != Ast.Type.INT) {
            throw new IllegalArgumentException(
                    "Condition must have integer type."
            );
        }
    }

    public void checkAssignment(
            Ast.Type target,
            Ast.Type value) {

        if (!canAssign(target, value)) {
            throw new IllegalArgumentException(
                    "Cannot assign " + value +
                            " to " + target + "."
            );
        }
    }

    public void checkReturn(
            Ast.Type expected,
            Ast.Type actual) {

        if (expected == Ast.Type.VOID) {
            if (actual != null) {
                throw new IllegalArgumentException(
                        "Void function cannot return a value."
                );
            }
            return;
        }

        if (actual == null || !canAssign(expected, actual)) {
            throw new IllegalArgumentException(
                    "Invalid return type. Expected " + expected + "."
            );
        }
    }
}