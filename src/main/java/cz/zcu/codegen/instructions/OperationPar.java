package cz.zcu.codegen.instructions;

import java.util.Map;

/******************************************
 * Class with enum and method for definition of operations
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public record OperationPar(OPS op) implements Instruction.Par {

	/**
	 * Returns string representation of the operation
	 *
	 * @return string representation of the operation
	 **/
	@Override
	public String getString() {
		return String.format("%d", op.ordinal() + 1);
	}

	/*********************************************************
	 * Enum with definitions of operations that are possible in Pelisky
	 *********************************************************/
	public enum OPS {
		UMIN, ADD, SUB, MUL, DIV, MOD, ODD, EQU, NEQ, LES, MEQ, MOR, LEQ
	}

	/**
	 * Map mapping operations to our operations enum
	 **/
	private static final Map<String, OperationPar> optopar = Map.ofEntries(
			Map.entry("+", new OperationPar(OPS.ADD)),
			Map.entry("-", new OperationPar(OPS.SUB)),
			Map.entry("*", new OperationPar(OPS.MUL)),
			Map.entry("/", new OperationPar(OPS.DIV)),
			Map.entry("%", new OperationPar(OPS.MOD)),
			Map.entry("=", new OperationPar(OPS.EQU)),
			Map.entry("!=", new OperationPar(OPS.NEQ)),
			Map.entry("<", new OperationPar(OPS.LES)),
			Map.entry("<=", new OperationPar(OPS.LEQ)),
			Map.entry(">", new OperationPar(OPS.MOR)),
			Map.entry(">=", new OperationPar(OPS.MEQ))
			);

	/**
	 * Get operation from char
	 *
	 * @param operator operator in String
	 * @return enum of the operation
	 **/
	public static OperationPar fromcharacter(String operator) {
		return optopar.get(operator);
	}
}
