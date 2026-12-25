package cz.zcu.codegen;

import cz.zcu.ast.nodes.BlockNode;
import cz.zcu.codegen.instructions.LabelInstruction;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.exceptions.UnknownSymbolException;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the code generator.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class CodeGeneratorTest {

    @Test
    void programStructure() {
        String code = TestCompiler.compile(TestCompiler.program("writeln(1);"));
        assertTrue(code.startsWith("JMP 0 @program_start"), code);
        assertTrue(code.contains("INT 0 3\n"));
        assertTrue(code.endsWith("RET 0 0\n"), code);
    }

    @Test
    void emitInstruction() {
        var generator = new CodeGenerator();
        assertEquals("LIT 0 7\n", generator.emitInstruction(new LitInstruction(7)));
        assertTrue(generator.emitInstruction(new LabelInstruction("lbl")).startsWith("@lbl"));
    }

    @Test
    void semanticErrorIsWrapped() {
        var e = assertThrows(RuntimeException.class, () -> TestCompiler.compile(TestCompiler.program("x := 1;")));
        assertInstanceOf(UnknownSymbolException.class, e.getCause());
    }

    @Test
    void rootMustBeProgram() {
        assertEquals("ERROR", new CodeGenerator().compile(new BlockNode()));
        TestCompiler.resetScopes();
    }

}
