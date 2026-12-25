package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the unary minus node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class UnaryMinusNodeTest {

    @Test
    void numbersCanBeNegated() throws Exception {
        var minus = new UnaryMinusNode(new IntegerNode(5));
        minus.analyze(TestCompiler.freshScope());
        assertEquals(Symbol.VarType.INT, minus.getExpressionResultType());
        assertEquals(-5, minus.getResult(null).integer());
        assertEquals(-1.5, new UnaryMinusNode(new RealNode(1.5)).getResult(null).real(), 1e-9);
    }

    @Test
    void boolCannotBeNegated() {
        var minus = new UnaryMinusNode(new BooleanNode(true));
        assertThrows(TypeMismatchException.class, () -> minus.analyze(TestCompiler.freshScope()));
    }

    @Test
    void generatesUminus() {
        assertEquals("LIT 0 5\nOPR 0 1\n",
                TestCompiler.emit(new UnaryMinusNode(new IntegerNode(5)).generate(TestCompiler.freshScope())));
    }

}
