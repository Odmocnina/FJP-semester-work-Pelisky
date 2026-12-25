package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the boolean literal node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class BooleanNodeTest {

    @Test
    void trueAndFalseAreOneAndZero() {
        var scope = TestCompiler.freshScope();
        assertEquals("LIT 0 1\n", TestCompiler.emit(new BooleanNode(true).generate(scope)));
        assertEquals("LIT 0 0\n", TestCompiler.emit(new BooleanNode(false).generate(scope)));
    }

    @Test
    void typeAndValue() {
        assertEquals(Symbol.VarType.BOOL, new BooleanNode(true).getExpressionResultType());
        assertTrue(new BooleanNode(true).getResult(null).bool());
    }

}
