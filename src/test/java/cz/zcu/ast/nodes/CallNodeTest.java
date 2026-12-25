package cz.zcu.ast.nodes;

import cz.zcu.exceptions.UnknownSymbolException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the procedure/function call node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class CallNodeTest {

    private static Exception compileError(String statements) {
        var e = assertThrows(RuntimeException.class, () -> TestCompiler.compile(TestCompiler.program(statements)));
        return (Exception) (e.getCause() != null ? e.getCause() : e);
    }

    @Test
    void readIsRecognized() {
        assertTrue(new CallNode("read", new ArrayList<>()).isRead());
        assertFalse(new CallNode("writeln", new ArrayList<>()).isRead());
    }

    @Test
    void invalidCalls() {
        assertInstanceOf(UnknownSymbolException.class, compileError("doesNotExist();"));
        assertInstanceOf(cz.zcu.exceptions.IncorrectNumberOfArugumentsException.class, compileError("writeln();"));
        assertInstanceOf(cz.zcu.exceptions.IncorrectNumberOfArugumentsException.class, compileError("var int a := read(5);"));
        assertNotNull(compileError("read();"));
    }

    private static String programWithProcedure(String name, String call) {
        return "Program " + TestCompiler.unique("P") + ";\nProcedures {\n" + name + "(a: int) {\n}\n}\nCode {\n"
                + call + "\n}\n";
    }

    @Test
    void wrongArguments() {
        String first = TestCompiler.unique("p");
        assertThrows(RuntimeException.class, () -> TestCompiler.compile(programWithProcedure(first, first + "(1, 2);")));
        String second = TestCompiler.unique("p");
        assertThrows(RuntimeException.class, () -> TestCompiler.compile(programWithProcedure(second, second + "(1.5);")));
    }

    @Test
    void readTargetType() {
        var read = new CallNode("read", new ArrayList<>());
        read.setReadTargetType(Symbol.VarType.REAL);
        assertEquals(Symbol.VarType.REAL, read.getExpressionResultType());
    }

}
