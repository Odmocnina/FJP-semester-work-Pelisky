package cz.zcu.symboltable;

import cz.zcu.ast.nodes.IntegerNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the symbol table entries.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class SymbolTest {

    @Test
    void shortConstructors() {
        var variable = new Symbol("x", Symbol.SymbolType.VARIABLE, Symbol.VarType.INT, 3);
        assertEquals(0, variable.level());
        assertEquals("x", variable.identifier());
        assertEquals(3, variable.address());
        assertNull(variable.value());
        var value = new IntegerNode(1);
        assertSame(value, new Symbol("C", Symbol.SymbolType.CONSTANT, Symbol.VarType.INT, -1, value).value());
    }

    @Test
    void enums() {
        assertEquals(5, Symbol.VarType.values().length);
        assertEquals(Symbol.SymbolType.ARRAY, Symbol.SymbolType.valueOf("ARRAY"));
    }

}
