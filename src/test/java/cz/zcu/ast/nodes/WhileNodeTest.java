package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the while loop.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class WhileNodeTest {

    @Test
    void loopRunsUntilConditionIsFalse() {
        assertEquals("0\n1\n2\n", TestCompiler.run(TestCompiler.program(
                "var int i := 0;\nwhile (<(i, 3)) do {\nwriteln(i);\ni := +(i, 1);\n}")));
    }

    @Test
    void conditionMustBeBool() {
        var node = new WhileNode(new IntegerNode(1), new BlockNode());
        assertThrows(TypeMismatchException.class, () -> node.analyze(TestCompiler.freshScope()));
        TestCompiler.resetScopes();
    }

}
