package cz.zcu.codegen.instructions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the operation parameter of OPR.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class OperationParTest {

    @Test
    void operatorsMapToOperations() {
        assertEquals(OperationPar.OPS.ADD, OperationPar.fromcharacter("+").op());
        assertEquals(OperationPar.OPS.MOD, OperationPar.fromcharacter("%").op());
        assertEquals(OperationPar.OPS.MEQ, OperationPar.fromcharacter(">=").op());
        assertNull(OperationPar.fromcharacter("?"));
    }

    @Test
    void codeIsOrdinalPlusOne() {
        assertEquals("1", new OperationPar(OperationPar.OPS.UMIN).getString());
        assertEquals("8", new OperationPar(OperationPar.OPS.EQU).getString());
        assertEquals("13", new OperationPar(OperationPar.OPS.LEQ).getString());
    }

}
