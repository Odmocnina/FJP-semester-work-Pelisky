package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the if-else node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class IfElseNodeTest {

    @Test
    void bothBranches() {
        assertEquals("1\n2\n", TestCompiler.run(TestCompiler.program(
                "if (true) then {\nwriteln(1);\n} else {\nwriteln(0);\n}\n"
                        + "if (false) then {\nwriteln(0);\n} else {\nwriteln(2);\n}")));
    }

    @Test
    void withoutElse() {
        assertEquals("3\n", TestCompiler.run(TestCompiler.program("if (false) then {\nwriteln(9);\n}\nwriteln(3);")));
    }

    @Test
    void conditionMustBeBool() {
        var node = new IfElseNode(new IntegerNode(1), new BlockNode(), null);
        assertThrows(TypeMismatchException.class, () -> node.analyze(TestCompiler.freshScope()));
    }

}
