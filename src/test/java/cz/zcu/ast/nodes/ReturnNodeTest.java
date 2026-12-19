package cz.zcu.ast.nodes;

import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the return statement.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ReturnNodeTest {

    @Test
    void returnOutsideOfFunction() {
        var e = assertThrows(RuntimeException.class, () -> TestCompiler.compile(TestCompiler.program("return 1;")));
        assertInstanceOf(cz.zcu.exceptions.MisplacedReturnException.class, e.getCause());
    }

    @Test
    void returnsLiteral() {
        String name = TestCompiler.unique("f");
        assertEquals("2\n", TestCompiler.run("Program " + TestCompiler.unique("P") + ";\nFunctions {\n"
                + name + "(): int {\nreturn 2;\n}\n}\nCode {\nwriteln(" + name + "());\n}\n"));
    }

}
