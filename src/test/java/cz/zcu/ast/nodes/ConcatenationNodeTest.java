package cz.zcu.ast.nodes;

import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the concatenation node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ConcatenationNodeTest {

    @Test
    void sizeTypeAndValue() {
        var concat = new ConcatenationNode(new ArrayList<>(List.of(new StringNode("ab"), new StringNode("cde"))));
        assertEquals(5, concat.getSize());
        assertEquals(Symbol.VarType.STR, concat.getExpressionResultType());
        assertEquals("abcde", concat.getResult(null).str());
    }

    @Test
    void elementsAreNotImplemented() {
        var concat = new ConcatenationNode(new ArrayList<>(List.of(new StringNode("a"))));
        assertThrows(NotImplementedException.class, concat::getElements);
    }

    @Test
    void generatesAllOperands() {
        var concat = new ConcatenationNode(new ArrayList<>(List.of(new StringNode("a"), new StringNode("b"))));
        assertEquals("LIT 0 97\nLIT 0 98\n", TestCompiler.emit(concat.generate(TestCompiler.freshScope())));
    }

}
