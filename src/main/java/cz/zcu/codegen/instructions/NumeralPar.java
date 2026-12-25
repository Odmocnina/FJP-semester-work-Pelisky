package cz.zcu.codegen.instructions;

/********************************************
 * Numeric parameter of an instruction
 *
 * @param par numeric value of the parameter
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public record NumeralPar(long par) implements Instruction.Par {

	/**
	 * Converts the parameter to its text form used in the generated code
	 *
	 * @return value of the parameter as a decimal number
	 **/
	@Override
	public String getString() {
		return String.format("%d", par);
	}
}
