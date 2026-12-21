package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the ternary operator node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class TernaryNodeTest {

    @Test
    void conditionMustBeBool() {
        var t = new TernaryNode(new IntegerNode(1), new IntegerNode(2), new IntegerNode(3));
        assertThrows(TypeMismatchException.class, () -> t.analyze(TestCompiler.freshScope()));
    }

    @Test
    void branchesMustHaveSameType() {
        var t = new TernaryNode(new BooleanNode(true), new IntegerNode(2), new RealNode(3.0));
        assertThrows(TypeMismatchException.class, () -> t.analyze(TestCompiler.freshScope()));
    }

    @Test
    void typeAndConstantValue() throws Exception {
        var t = new TernaryNode(new BooleanNode(false), new IntegerNode(2), new IntegerNode(3));
        t.analyze(TestCompiler.freshScope());
        assertEquals(Symbol.VarType.INT, t.getExpressionResultType());
        assertEquals(3, t.getResult(null).integer());
    }

    @Test
    void runtime() {
        assertEquals("9\n", TestCompiler.run(TestCompiler.program("var int a := 4;\nwriteln(?(>(a, 9), a, 9));")));
    }

}
