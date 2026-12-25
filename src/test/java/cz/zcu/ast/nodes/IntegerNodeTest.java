package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the integer literal node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class IntegerNodeTest {

    @Test
    void typeAndCode() {
        var node = new IntegerNode(42);
        assertEquals(Symbol.VarType.INT, node.getExpressionResultType());
        assertEquals("LIT 0 42\n", TestCompiler.emit(node.generate(TestCompiler.freshScope())));
    }

    @Test
    void constantValue() {
        var node = new IntegerNode(-3);
        assertEquals(-3, node.getResult(null).integer());
        assertEquals(-3, assertInstanceOf(IntegerNode.class, node.optimize(null)).value);
    }

}
