package cz.zcu.codegen.instructions;

/******************************************
 * Class for representing LIT (loading value to the top of the stack) instruction
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public final class LitInstruction extends Instruction<NumeralPar> {

	/**
	 * Creates the LIT instruction
	 *
	 * @param value which is supposed to be stored at the top of the stack
	 **/
	public LitInstruction(int value) {
		super("LIT", 0, new NumeralPar(value));
	}
}
