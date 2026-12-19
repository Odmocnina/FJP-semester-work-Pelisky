package cz.zcu.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the compiler constants.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ConstantsTest {

    @Test
    void scaleIsPowerOfTen() {
        int scale = Constants.REAL_NUMBERS_SCALE;
        while (scale % 10 == 0) {
            scale /= 10;
        }
        assertEquals(1, scale);
    }

    @Test
    void builtInNames() {
        assertEquals("writeln", Constants.WRITE_PROC);
        assertEquals("read", Constants.READ_PROC);
    }

}
