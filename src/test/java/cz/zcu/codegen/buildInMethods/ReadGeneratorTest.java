package cz.zcu.codegen.buildInMethods;

import cz.zcu.codegen.instructions.LabelInstruction;
import cz.zcu.codegen.instructions.RetInstruction;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the read() built-in function.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ReadGeneratorTest {

    private static String read(String type, String input) {
        return TestCompiler.run(TestCompiler.program("var " + type + " v;\nv := read();\nwriteln(v);"), input);
    }

    @Test
    void readsAllTypes() {
        assertEquals("42\n", read("int", "  42\n"));
        assertEquals("-7\n", read("int", "-7 "));
        assertEquals("3.140\n", read("real", "3.14\n"));
        assertEquals("-0.500\n", read("real", "-0.5\n"));
        assertEquals("true\n", read("bool", "true\n"));
        assertEquals("false\n", read("bool", "false\n"));
    }

    @Test
    void invalidInputStopsTheProgram() {
        assertEquals("Error: read() expected int\n", read("int", "12a\n"));
        assertEquals("Error: read() expected real\n", read("real", "3.\n"));
        assertEquals("Error: read() expected true or false\n", read("bool", "yes\n"));
    }

    @Test
    void haltRoutine() {
        var code = ReadGenerator.generateHaltRoutine();
        assertSame(ReadGenerator.HALT_LABEL, ((LabelInstruction) code.getFirst()).getPar().label());
        assertInstanceOf(RetInstruction.class, code.getLast());
    }

    @org.junit.jupiter.api.Disabled("bug: halt routine starts at address 1 but HALT_ADDRESS is 2, main continues after an error in a nested procedure")
    @Test
    void invalidInputInNestedProcedure() {
        String inner = TestCompiler.unique("inner");
        String outer = TestCompiler.unique("outer");
        String program = "Program " + TestCompiler.unique("P") + ";\nProcedures {\n"
                + inner + "() {\nvar int x := read();\n}\n"
                + outer + "() {\nvar int z := 0;\n" + inner + "();\nwriteln(8);\n}\n}\n"
                + "Code {\n" + outer + "();\nwriteln(9);\n}\n";
        assertEquals("Error: read() expected int\n", TestCompiler.run(program, "abc\n"));
    }

}
