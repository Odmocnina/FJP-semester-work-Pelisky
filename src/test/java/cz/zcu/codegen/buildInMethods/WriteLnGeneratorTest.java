package cz.zcu.codegen.buildInMethods;

import cz.zcu.ast.nodes.StringNode;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the writeln built-in function.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class WriteLnGeneratorTest {

    @Test
    void printsNumbers() {
        assertEquals("0\n-12\n12345\n", TestCompiler.run(TestCompiler.program("writeln(0);\nwriteln(-12);\nwriteln(12345);")));
    }

    @Test
    void printsRealsAndBools() {
        assertEquals("3.140\n-0.050\ntrue\nfalse\n", TestCompiler.run(TestCompiler.program(
                "writeln(3.14);\nwriteln(-0.05);\nwriteln(true);\nwriteln(false);")));
    }

    @Test
    void unsupportedType() {
        assertThrows(IllegalArgumentException.class,
                () -> WriteLnGenerator.generateWriteLn(new StringNode("ab"), TestCompiler.freshScope(), 3));
    }

}
