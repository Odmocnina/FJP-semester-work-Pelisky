package cz.zcu.codegen.instructions;

/******************************************
 * Class for representing the PLD (dynamic LOD) instruction
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ******************************************/
public final class DLodInstruction extends Instruction<NumeralPar> {

	/**
	 * Constructor for the instruction
	 **/
	public DLodInstruction() {
		super("PLD", 0, new NumeralPar(0));
	}
}
