package cz.zcu;

import cz.zcu.testutil.TestCompiler;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the error listener in Main.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class MainTest {

    @Test
    void errorListenerThrowsWithPosition() {
        var e = assertThrows(ParseCancellationException.class,
                () -> Main.ThrowingErrorListener.INSTANCE.syntaxError(null, null, 3, 7, "bad token", null));
        assertTrue(e.getMessage().contains("line: 3"));
        assertTrue(e.getMessage().contains("character 7"));
    }

    @Test
    void syntaxErrorInProgramIsReported() {
        assertThrows(ParseCancellationException.class,
                () -> TestCompiler.parse("Program Broken;\nCode {\n var int a := 1\n}\n"));
    }

}
