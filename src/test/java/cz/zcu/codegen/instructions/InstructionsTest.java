package cz.zcu.codegen.instructions;

import cz.zcu.codegen.CodeGenerator;
import cz.zcu.symboltable.Symbol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of all PL/0 instruction classes and their parameters.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class InstructionsTest {

    private static String emit(Instruction<? extends Instruction.Par> instruction) {
        return new CodeGenerator().emitInstruction(instruction).trim();
    }

    @Test
    void numericInstructions() {
        assertEquals("LIT 0 5", emit(new LitInstruction(5)));
        assertEquals("INT 0 -3", emit(new IntInstruction(-3)));
        assertEquals("STO 1 4", emit(new StoreInstruction(1, 4)));
        assertEquals("LOD 0 6", emit(new LodInstruction(6)));
        assertEquals("LOD 2 6", emit(new LodInstruction(6, 2)));
        assertEquals("LOD 0 9", emit(new LodInstruction(new Symbol("x", Symbol.SymbolType.VARIABLE, Symbol.VarType.INT, 9))));
    }

    @Test
    void instructionsWithoutParameter() {
        assertEquals("RET 0 0", emit(new RetInstruction()));
        assertEquals("REA 0 0", emit(new ReadInstruction()));
        assertEquals("WRI 0 0", emit(new WriteInstruction()));
        assertEquals("PLD 0 0", emit(new DLodInstruction()));
    }

    @Test
    void jumpsAndCalls() {
        var target = new AddressPar(Label.addLabel("target"));
        assertEquals("JMP 0 " + target.getString(), emit(new JumpInstruction(target)));
        assertEquals("JMC 0 " + target.getString(), emit(new CondJumpInstruction(target)));
        assertEquals("CAL 0 " + target.getString(), emit(new CalInstruction(target)));
        assertEquals("CAL 1 " + target.getString(), emit(new CalInstruction(1, target)));
    }

    @Test
    void operationsAndParameters() {
        assertEquals("OPR 0 2", emit(new OperationInstruction(OperationPar.OPS.ADD)));
        assertEquals("OPR 0 10", emit(new OperationInstruction(new OperationPar(OperationPar.OPS.LES))));
        assertEquals("42", new NumeralPar(42).getString());
        var instruction = new LitInstruction(1);
        assertEquals("LIT", instruction.getOpcode());
        assertEquals(0, instruction.getLevel());
        assertEquals(new NumeralPar(1), instruction.getPar());
    }

    @Test
    void labelInstruction() {
        var label = new LabelInstruction("here");
        assertEquals("", label.getOpcode());
        assertTrue(label.getPar().getString().startsWith("@here"));
    }

}
