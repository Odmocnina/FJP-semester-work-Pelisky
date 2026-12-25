package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the constant declaration node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ConstDeclNodeTest {

    @Test
    void constantIsFoldedIntoGlobalScope() throws Exception {
        String name = TestCompiler.unique("C");
        var plus = new OperationNode("+", new ArrayList<>(List.of(new IntegerNode(2), new IntegerNode(3))));
        new ConstDeclNode("int", name, plus).analyze(SymbolTable.GLOBAL_SCOPE);
        var symbol = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(SymbolTable.GLOBAL_SCOPE, name);
        assertEquals(Symbol.SymbolType.CONSTANT, symbol.stype());
        assertEquals(5, assertInstanceOf(IntegerNode.class, symbol.value()).value);
    }

    @Test
    void redeclarationAndNonConstantValue() throws Exception {
        String name = TestCompiler.unique("C");
        new ConstDeclNode("int", name, new IntegerNode(1)).analyze(SymbolTable.GLOBAL_SCOPE);
        assertThrows(cz.zcu.exceptions.VariableRedeclarationException.class,
                () -> new ConstDeclNode("int", name, new IntegerNode(2)).analyze(SymbolTable.GLOBAL_SCOPE));
        assertThrows(cz.zcu.exceptions.NotConstexprException.class,
                () -> new ConstDeclNode("int", TestCompiler.unique("C"), new IdentificationNode("someVariable"))
                        .analyze(SymbolTable.GLOBAL_SCOPE));
    }

    @Test
    void generatesNothing() {
        assertTrue(new ConstDeclNode("int", "X", new IntegerNode(1)).generate(SymbolTable.GLOBAL_SCOPE).isEmpty());
    }

}
