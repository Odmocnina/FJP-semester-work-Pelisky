package cz.zcu.codegen.instructions;


/******************************************
 * Class for representing the PST (dynamic STO) instruction
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ******************************************/
public final class DStorInstruction extends Instruction<NumeralPar> {

	/**
	 * Constructor for the instruction
	 **/
	public DStorInstruction() {
		super("PST", 0, new NumeralPar(0));
	}
}
