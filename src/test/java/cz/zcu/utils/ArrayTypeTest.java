package cz.zcu.utils;

import cz.zcu.symboltable.Symbol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of parsing array types.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ArrayTypeTest {

    @Test
    void parse() {
        var type = ArrayType.ParseType("array-real-5");
        assertEquals(Symbol.VarType.REAL, type.type());
        assertEquals(5, type.length());
        assertEquals("array", type.array());
    }

    @Test
    void invalidType() {
        assertThrows(RuntimeException.class, () -> ArrayType.ParseType("array-int"));
    }

}
