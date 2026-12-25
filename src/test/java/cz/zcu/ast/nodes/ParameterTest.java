package cz.zcu.ast.nodes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the procedure/function parameter record.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ParameterTest {

    @Test
    void toStringAndEquality() {
        var p = new Parameter("x", "int");
        assertEquals("x: int", p.toString());
        assertEquals(new Parameter("x", "int"), p);
        assertEquals("int", p.type());
    }

}
