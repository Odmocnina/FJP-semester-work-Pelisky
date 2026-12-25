package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the until-repeat loop.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class UntilRepeatNodeTest {

    @Test
    void checksConditionFirst() {
        assertEquals("3\n2\n1\n", TestCompiler.run(TestCompiler.program(
                "var int i := 3;\nuntil (=(i, 0)) repeat {\nwriteln(i);\ni := -(i, 1);\n}")));
        assertEquals("", TestCompiler.run(TestCompiler.program("until (true) repeat {\nwriteln(1);\n}")));
    }

    @Test
    void conditionMustBeBool() {
        var node = new UntilRepeatNode(new IntegerNode(0), new BlockNode());
        assertThrows(TypeMismatchException.class, () -> node.analyze(TestCompiler.freshScope()));
        TestCompiler.resetScopes();
    }

}
