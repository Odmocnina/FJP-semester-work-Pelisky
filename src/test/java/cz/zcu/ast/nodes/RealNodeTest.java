package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the real literal node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class RealNodeTest {

    @Test
    void typeAndScaledCode() {
        var node = new RealNode(2.5);
        assertEquals(Symbol.VarType.REAL, node.getExpressionResultType());
        assertEquals("LIT 0 2500\n", TestCompiler.emit(node.generate(TestCompiler.freshScope())));
    }

    @Test
    void constantValue() {
        assertEquals(3.14, new RealNode(3.14).getResult(null).real(), 1e-9);
    }

}
