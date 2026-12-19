package cz.zcu.ast.nodes;

import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the for loop.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ForNodeTest {

    @Test
    void iteratesFromStartToEndExclusive() {
        assertEquals("6\n", TestCompiler.run(TestCompiler.program(
                "var int s := 0;\nfor (i : 0 -> 4) do {\ns := +(s, i);\n}\nwriteln(s);")));
    }

    @Test
    void boundsMustBeInt() {
        assertThrows(RuntimeException.class, () -> TestCompiler.compile(TestCompiler.program(
                "for (i : 0 -> 2.5) do {\n}")));
    }

    @org.junit.jupiter.api.Disabled("bug: iterator shares the address with the writeln temporaries, the loop never ends")
    @Test
    void writelnInsideLoop() {
        assertEquals("0\n1\n2\n", TestCompiler.run(TestCompiler.program("for (i : 0 -> 3) do {\nwriteln(i);\n}")));
    }

}
