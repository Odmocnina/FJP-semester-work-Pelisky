package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the do-while loop.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class DoWhileNodeTest {

    @Test
    void bodyRunsAtLeastOnce() {
        assertEquals("10\n", TestCompiler.run(TestCompiler.program(
                "var int i := 10;\ndo {\nwriteln(i);\ni := +(i, 1);\n} while (<(i, 5));")));
    }

    @Test
    void conditionMustBeBool() {
        var node = new DoWhileNode(new RealNode(1.0), new BlockNode());
        assertThrows(TypeMismatchException.class, () -> node.analyze(TestCompiler.freshScope()));
        TestCompiler.resetScopes();
    }

}
