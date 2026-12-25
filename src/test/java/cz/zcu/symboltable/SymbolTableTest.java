package cz.zcu.symboltable;

import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the symbol table and its scopes.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class SymbolTableTest {

    private static final SymbolTable TABLE = SymbolTable.SYMBOL_TABLE;

    @Test
    void lookupGoesToParentScopes() {
        var parent = TestCompiler.freshScope();
        var child = TABLE.pushScope(parent, "child");
        TABLE.putLocalVariable(parent, "x", Symbol.VarType.INT);
        assertNotNull(TABLE.getSymbol(child, "x"));
        assertNull(TABLE.getSymbolLocalOnly(child, "x"));
        assertNull(TABLE.getSymbol(child, "missing"));
        assertSame(parent, child.getParent());
        assertSame(child, parent.getChild("child"));
        assertEquals("child", child.getFuncname());
    }

    @Test
    void addressesOfVariables() {
        var scope = TestCompiler.freshScope();
        int first = SymbolTable.FIRST_VARIABLE_ADDRESS;
        assertEquals(first, TABLE.putLocalVariable(scope, "a", Symbol.VarType.INT).address());
        assertEquals(first + 1, TABLE.putLocalVariable(scope, "b", Symbol.VarType.INT).address());
        assertEquals(-1, TABLE.putParameter(scope, "p", Symbol.VarType.INT, -1).address());
        assertEquals(2, scope.getLocalVariableCount());
    }

    @Test
    void anonymousVariablesHaveUniqueNames() {
        var scope = TestCompiler.freshScope();
        var first = TABLE.putAnonymousVariable(scope);
        var second = TABLE.putAnonymousVariable(scope);
        assertNotEquals(first.identifier(), second.identifier());
    }

    @Test
    void pushAndPopCurrentScope() {
        TestCompiler.resetScopes();
        var pushed = TABLE.pushScope("inner");
        TABLE.putSymbol(new Symbol("y", Symbol.SymbolType.VARIABLE, Symbol.VarType.BOOL, 3));
        assertNotNull(TABLE.getSymbol("y"));
        assertNotNull(TABLE.getSymbolLocalOnly("y"));
        assertSame(SymbolTable.GLOBAL_SCOPE, TABLE.popScope());
        assertSame(SymbolTable.GLOBAL_SCOPE, TABLE.popScope());
        assertSame(SymbolTable.GLOBAL_SCOPE, pushed.getParent());
    }

}
