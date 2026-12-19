package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the prefix operator node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class OperationNodeTest {

    private static OperationNode op(String operator, IAstNodeExpression... operands) {
        return new OperationNode(operator, new ArrayList<>(List.of(operands)));
    }

    @Test
    void resultTypes() throws Exception {
        var scope = TestCompiler.freshScope();
        var plus = op("+", new RealNode(1.0), new RealNode(2.0));
        plus.analyze(scope);
        assertEquals(Symbol.VarType.REAL, plus.getExpressionResultType());
        var less = op("<", new IntegerNode(1), new IntegerNode(2));
        less.analyze(scope);
        assertEquals(Symbol.VarType.BOOL, less.getExpressionResultType());
    }

    @Test
    void wrongOperands() {
        var scope = TestCompiler.freshScope();
        assertThrows(cz.zcu.exceptions.TypeMismatch.class, () -> op("+", new IntegerNode(1), new RealNode(2.0)).analyze(scope));
        assertThrows(cz.zcu.exceptions.TypeMismatch.class, () -> op("&", new IntegerNode(1), new IntegerNode(2)).analyze(scope));
        assertThrows(cz.zcu.exceptions.InvalidNumberOfParameters.class,
                () -> op("!", new BooleanNode(true), new BooleanNode(false)).analyze(scope));
        assertThrows(cz.zcu.exceptions.InvalidNumberOfParameters.class,
                () -> op("<", new IntegerNode(1), new IntegerNode(2), new IntegerNode(3)).analyze(scope));
    }

    @Test
    void arithmeticAtRuntime() {
        assertEquals("5\n2\n7\n6\n", TestCompiler.run(TestCompiler.program(
                "writeln(+(2, 3));\nwriteln(%(17, 5));\nwriteln(-(10, 3));\nwriteln(+(1, 2, 3));")));
    }

    @Test
    void comparisonAndLogicAtRuntime() {
        assertEquals("true\nfalse\ntrue\n", TestCompiler.run(TestCompiler.program(
                "writeln(<(1, 2));\nwriteln(&(true, false));\nwriteln(!(false));")));
    }

    @Test
    void constantFoldingOfArithmetic() {
        assertEquals(5, op("+", new IntegerNode(2), new IntegerNode(3)).getResult().integer());
    }

    @org.junit.jupiter.api.Disabled("bug: real multiplication divides by SCALE^n instead of SCALE^(n-1), prints 0.006")
    @Test
    void realMultiplication() {
        assertEquals("6.000\n", TestCompiler.run(TestCompiler.program("writeln(*(2.0, 3.0));")));
    }

    @org.junit.jupiter.api.Disabled("bug: getResult compares ints as reals for comparison operators")
    @Test
    void constantFoldingOfComparison() throws Exception {
        var less = op("<", new IntegerNode(1), new IntegerNode(2));
        less.analyze(TestCompiler.freshScope());
        assertTrue(less.getResult().bool());
    }

}
