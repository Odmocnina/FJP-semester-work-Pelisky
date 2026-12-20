package cz.zcu.ast.nodes;

import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the assignment to an array element.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ArrayAssignNodeTest {

    @Test
    void runtime() {
        assertEquals("9\n2\n", TestCompiler.run(TestCompiler.program(
                "var array-int-2 a := [1, 2];\na[0] := 9;\nwriteln(a[0]);\nwriteln(a[1]);")));
    }

    @Test
    void elementTypeMustMatch() {
        assertThrows(RuntimeException.class, () -> TestCompiler.compile(TestCompiler.program(
                "var array-int-2 a := [1, 2];\na[0] := true;")));
    }

    @Test
    void variableIndexIsNotImplementedYet() {
        var e = assertThrows(RuntimeException.class, () -> TestCompiler.compile(TestCompiler.program(
                "var array-int-2 a := [1, 2];\nvar int i := 1;\na[i] := 5;")));
        assertInstanceOf(NotImplementedException.class, e.getCause());
    }

}
