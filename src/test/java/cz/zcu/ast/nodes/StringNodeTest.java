package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the string literal node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class StringNodeTest {

    @Test
    void sizeAndElements() {
        var node = new StringNode("ab");
        assertEquals(2, node.getSize());
        assertEquals('a', assertInstanceOf(IntegerNode.class, node.getElements().get(0)).value);
        assertEquals(Symbol.VarType.STR, node.getExpressionResultType());
        assertEquals("ab", node.getResult(null).str());
    }

    @Test
    void emptyStringIsVoid() {
        var node = new StringNode("");
        assertTrue(node.isEmpty());
        assertEquals(Symbol.VarType.VOID, node.getExpressionResultType());
    }

    @Test
    void generatesOneLiteralPerCharacter() {
        assertEquals("LIT 0 104\nLIT 0 105\n", TestCompiler.emit(new StringNode("hi").generate(TestCompiler.freshScope())));
    }

}
