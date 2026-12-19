package cz.zcu.ast.nodes;

import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the root program node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ProgramNodeTest {

    @Test
    void emptyProgramRuns() {
        assertEquals("", TestCompiler.run("Program " + TestCompiler.unique("P") + ";\nCode {\n}\n"));
    }

    @Test
    void proceduresAreDeclaredGlobally() throws Exception {
        String name = TestCompiler.unique("p");
        TestCompiler.compile("Program " + TestCompiler.unique("P") + ";\nProcedures {\n" + name + "() {\n}\n}\nCode {\n}\n");
        assertNotNull(SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(SymbolTable.GLOBAL_SCOPE, name));
    }

    @Test
    void codeStartsWithJumpToMain() throws Exception {
        TestCompiler.resetScopes();
        var program = new ProgramNode("X", new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), null);
        program.analyze(SymbolTable.GLOBAL_SCOPE);
        String code = TestCompiler.emit(program.generate(SymbolTable.GLOBAL_SCOPE));
        assertTrue(code.startsWith("JMP 0 @main"), code);
    }

}
