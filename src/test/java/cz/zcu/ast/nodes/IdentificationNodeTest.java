package cz.zcu.ast.nodes;

import cz.zcu.exceptions.UnknownSymbolException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the node for using a variable or a constant.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class IdentificationNodeTest {

    @Test
    void unknownVariable() {
        var id = new IdentificationNode("missing");
        assertThrows(UnknownSymbolException.class, () -> id.analyze(TestCompiler.freshScope()));
    }

    @Test
    void variableIsLoaded() throws Exception {
        var scope = TestCompiler.freshScope();
        SymbolTable.SYMBOL_TABLE.putLocalVariable(scope, "x", Symbol.VarType.REAL);
        var id = new IdentificationNode("x");
        id.analyze(scope);
        assertEquals(Symbol.VarType.REAL, id.getExpressionResultType());
        assertEquals("LOD 0 " + SymbolTable.FIRST_VARIABLE_ADDRESS + "\n", TestCompiler.emit(id.generate(scope)));
    }

    @Test
    void constantIsReplacedByItsValue() throws Exception {
        var scope = TestCompiler.freshScope();
        SymbolTable.SYMBOL_TABLE.putSymbol(scope, new Symbol("C", Symbol.SymbolType.CONSTANT, Symbol.VarType.INT, -1, new IntegerNode(9)));
        var id = new IdentificationNode("C");
        id.analyze(scope);
        assertEquals("LIT 0 9\n", TestCompiler.emit(id.generate(scope)));
    }

    @Test
    void symbolIsRequiredBeforeAnalysis() {
        assertThrows(RuntimeException.class, () -> new IdentificationNode("x").getSymbol());
    }

}
