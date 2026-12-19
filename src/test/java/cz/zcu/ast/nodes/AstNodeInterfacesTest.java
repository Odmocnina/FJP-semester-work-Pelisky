package cz.zcu.ast.nodes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the default methods of the AST node interfaces.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class AstNodeInterfacesTest {

    @Test
    void statementsAreNotOptimized() {
        assertNull(new AssignNode("x", new IntegerNode(1)).optimize());
    }

    @Test
    void nonConstantExpressionIsNotOptimized() {
        assertNull(new IdentificationNode("x").optimize());
        assertThrows(cz.zcu.exceptions.NotConstexprException.class, () -> new IdentificationNode("x").getResult());
    }

    @Test
    void arrayLiteralIsEmpty() {
        IAstNodeArrayLit empty = new StringNode("");
        assertTrue(empty.isEmpty());
    }

}
