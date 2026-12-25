package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of reading an array element.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ArrayUseNodeTest {

    @Test
    void literalAndVariableIndex() {
        assertEquals("7\n6\n", TestCompiler.run(TestCompiler.program(
                "var array-int-3 a := [5, 6, 7];\nvar int i := 1;\nwriteln(a[2]);\nwriteln(a[i]);")));
    }

    @Test
    void typeIsKnownOnlyAfterAnalysis() {
        assertThrows(RuntimeException.class, () -> new ArrayUseNode("a", new IntegerNode(0)).getExpressionResultType());
    }

    @Test
    void indexMustBeInt() {
        var scope = TestCompiler.freshScope();
        var use = new ArrayUseNode("a", new BooleanNode(true));
        assertThrows(TypeMismatchException.class, () -> use.analyze(scope));
    }

    @Test
    void onlyArraysCanBeIndexed() {
        var scope = TestCompiler.freshScope();
        SymbolTable.SYMBOL_TABLE.putLocalVariable(scope, "x", Symbol.VarType.INT);
        var use = new ArrayUseNode("x", new IntegerNode(0));
        assertThrows(cz.zcu.exceptions.IncorrectOperatorException.class, () -> use.analyze(scope));
    }

}
