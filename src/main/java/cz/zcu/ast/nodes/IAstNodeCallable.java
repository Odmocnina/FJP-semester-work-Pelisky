package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.AddressPar;
import cz.zcu.codegen.instructions.LabelInstruction;

import java.util.List;

/**
 * A common interface for functions and procedures
 */
public interface IAstNodeCallable extends IAstNode {
	/**
	 * Returns the parameters for the function.
	 *
	 * @return A list of {@link Parameter}s the function expects upon being called
	 */
	List<Parameter> getParams();

	/**
	 * Returns the {@link AddressPar} of the {@link LabelInstruction} used to jump to the callable.
	 * <p>
	 * Usage: {@snippet : new CalInstruction(callable.getLabel());}
	 * @return {@link AddressPar} referring to the address of this callable.
	 */
	AddressPar getLabel();
}
