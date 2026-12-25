package cz.zcu.ast.nodes;

import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the array literal node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ArrayLiteralNodeTest {

    private static ArrayLiteralNode of(IAstNodeExpression... elements) {
        return new ArrayLiteralNode(new ArrayList<>(List.of(elements)));
    }

    @Test
    void sizeAndType() {
        var array = of(new IntegerNode(1), new IntegerNode(2));
        assertEquals(2, array.getSize());
        assertEquals(Symbol.VarType.INT, array.getExpressionResultType());
        assertEquals(Symbol.VarType.VOID, of().getExpressionResultType());
        assertTrue(of().isEmpty());
    }

    @Test
    void mixedTypesAreRejected() {
        var array = of(new IntegerNode(1), new RealNode(2.5));
        assertThrows(TypeMismatchException.class, () -> array.analyze(TestCompiler.freshScope()));
    }

    @Test
    void generatesLiterals() {
        var code = of(new IntegerNode(4), new BooleanNode(true)).generate(TestCompiler.freshScope());
        assertEquals("LIT 0 4\nLIT 0 1\n", TestCompiler.emit(code));
    }

    @Test
    void nonLiteralElementIsNotImplemented() {
        var array = of(new IdentificationNode("x"));
        assertThrows(NotImplementedException.class, () -> array.generate(TestCompiler.freshScope()));
    }

}
