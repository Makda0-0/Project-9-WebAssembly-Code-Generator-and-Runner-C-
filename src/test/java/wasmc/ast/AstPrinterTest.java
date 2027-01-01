package wasmc.ast;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import wasmc.ast.Ast.BinaryOp;

class AstPrinterTest {

    @Test
    void multiplicationSitsBelowAddition() {
        // The tree for 2 + 3 * 4, built by hand until the parser exists.
        Ast.Expr product = new Ast.Binary(1, 7, BinaryOp.MUL,
                new Ast.IntLit(1, 5, 3), new Ast.IntLit(1, 9, 4));
        Ast.Expr sum = new Ast.Binary(1, 3, BinaryOp.ADD,
                new Ast.IntLit(1, 1, 2), product);

        String tree = AstPrinter.print(sum);
        System.out.print(tree);

        assertEquals("""
                Binary +
                  Int 2
                  Binary *
                    Int 3
                    Int 4
                """, tree);
    }
}
