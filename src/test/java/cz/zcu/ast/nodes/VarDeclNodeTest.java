package cz.zcu.ast.nodes;

import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the variable declaration node.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class VarDeclNodeTest {

    @Test
    void variableIsAddedToScope() throws Exception {
        var scope = TestCompiler.freshScope();
        new VarDeclNode("real", "r", new RealNode(1.5)).analyze(scope);
        var symbol = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(scope, "r");
        assertEquals(Symbol.SymbolType.VARIABLE, symbol.stype());
        assertEquals(Symbol.VarType.REAL, symbol.vtype());
        assertEquals(SymbolTable.FIRST_VARIABLE_ADDRESS, symbol.address());
    }

    @Test
    void typeMustMatch() {
        var decl = new VarDeclNode("int", "a", new BooleanNode(true));
        assertThrows(TypeMismatchException.class, () -> decl.analyze(TestCompiler.freshScope()));
    }

    @Test
    void sameNameTwice() throws Exception {
        var scope = TestCompiler.freshScope();
        new VarDeclNode("int", "a", null).analyze(scope);
        assertThrows(cz.zcu.exceptions.TakenIdentifierException.class, () -> new VarDeclNode("int", "a", null).analyze(scope));
    }

    @Test
    void invalidDeclarations() {
        var scope = TestCompiler.freshScope();
        assertThrows(cz.zcu.exceptions.StringVariableException.class, () -> new VarDeclNode("str", "s", null).analyze(scope));
        assertThrows(cz.zcu.exceptions.InvalidInitializerException.class,
                () -> new VarDeclNode("array-int-3", "a", null).analyze(scope));
        var twoElements = new ArrayLiteralNode(new ArrayList<>(List.of(new IntegerNode(1), new IntegerNode(2))));
        assertThrows(cz.zcu.exceptions.IncorrectNumberOfArugumentsException.class,
                () -> new VarDeclNode("array-int-3", "b", twoElements).analyze(scope));
    }

    @Test
    void runtimeInitialization() {
        assertEquals("-4\n", TestCompiler.run(TestCompiler.program("var int a := -4;\nwriteln(a);")));
    }

}
