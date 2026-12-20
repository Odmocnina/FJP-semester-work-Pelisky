package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the procedure declaration node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ProcDeclNodeTest {

    @Test
    void procedureWithParameters() {
        String name = TestCompiler.unique("p");
        assertEquals("5\n5\n", TestCompiler.run("Program " + TestCompiler.unique("P") + ";\nProcedures {\n"
                + name + "(x: int) {\nwriteln(x);\nwriteln(x);\n}\n}\nCode {\n" + name + "(5);\n}\n"));
    }

    @Test
    void declaredTwice() throws Exception {
        var proc = new ProcDeclNode(TestCompiler.unique("p"), new ArrayList<>(), new BlockNode());
        proc.declare();
        assertThrows(cz.zcu.exceptions.VariableRedeclarationException.class, proc::declare);
        assertEquals(Symbol.SymbolType.PROCEDURES,
                SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(SymbolTable.GLOBAL_SCOPE, proc.name).stype());
    }

    @Test
    void duplicateParameter() {
        var params = new ArrayList<>(List.of(new Parameter("a", "int"), new Parameter("a", "int")));
        var proc = new ProcDeclNode(TestCompiler.unique("p"), params, new BlockNode());
        TestCompiler.resetScopes();
        assertThrows(cz.zcu.exceptions.VariableRedeclarationException.class, () -> proc.analyze(SymbolTable.GLOBAL_SCOPE));
        TestCompiler.resetScopes();
    }

    @Test
    void paramsAndLabel() {
        var params = new ArrayList<>(List.of(new Parameter("a", "int")));
        var proc = new ProcDeclNode(TestCompiler.unique("p"), params, new BlockNode());
        assertEquals(params, proc.getParams());
        assertTrue(proc.getLabel().getString().startsWith("@proc_"));
    }

}
