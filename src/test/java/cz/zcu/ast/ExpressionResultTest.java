package cz.zcu.ast;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the compile-time expression results.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ExpressionResultTest {

    @Test
    void constructorsSetTheRightField() {
        assertEquals(5, new ExpressionResult(5).integer());
        assertEquals(2.5, new ExpressionResult(2.5).real(), 1e-9);
        assertTrue(new ExpressionResult(true).bool());
        assertEquals("ab", new ExpressionResult("ab").str());
    }

    @Test
    void numericCalculation() {
        var ints = List.of(new ExpressionResult(2), new ExpressionResult(3), new ExpressionResult(4));
        assertEquals(9, ExpressionResult.calculateNumeric(ints, Integer::sum, Double::sum, true).integer());
        var reals = List.of(new ExpressionResult(1.5), new ExpressionResult(2.0));
        assertEquals(3.0, ExpressionResult.calculateNumeric(reals, (a, b) -> a * b, (a, b) -> a * b, false).real(), 1e-9);
    }

    @Test
    void boolAndCompare() {
        var bools = List.of(new ExpressionResult(true), new ExpressionResult(false));
        assertFalse(ExpressionResult.calculateBool(bools, Boolean::logicalAnd).bool());
        assertTrue(ExpressionResult.calculateBool(bools, Boolean::logicalOr).bool());
        var ints = List.of(new ExpressionResult(1), new ExpressionResult(2));
        assertTrue(ExpressionResult.compare(ints, c -> c < 0, true).bool());
    }

}
