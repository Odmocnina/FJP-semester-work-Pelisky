package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the repeat-until loop.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class RepeatNodeTest {

    @Test
    void repeatsUntilConditionIsTrue() {
        assertEquals("0\n2\n4\n", TestCompiler.run(TestCompiler.program(
                "var int i := 0;\nrepeat {\nwriteln(i);\ni := +(i, 2);\n} until (>=(i, 6));")));
    }

    @Test
    void conditionMustBeBool() {
        var node = new RepeatNode(new IntegerNode(0), new BlockNode());
        assertThrows(TypeMismatchException.class, () -> node.analyze(TestCompiler.freshScope()));
        TestCompiler.resetScopes();
    }

}
