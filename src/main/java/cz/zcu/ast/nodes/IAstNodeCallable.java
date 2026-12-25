package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.AddressPar;
import cz.zcu.codegen.instructions.LabelInstruction;

import java.util.List;

/********************************************
 * A common interface for functions and procedures, i.e. nodes that can be called.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public interface IAstNodeCallable extends IAstNode {

	/**
	 * Returns the parameters for the function.
	 *
	 * @return A list of {@link Parameter}s the function expects upon being called
	 **/
	List<Parameter> getParams();

	/**
	 * Returns the {@link AddressPar} of the {@link LabelInstruction} used to jump to the callable.
	 *
	 * Usage: {@snippet : new CalInstruction(callable.getLabel());}
	 * @return {@link AddressPar} referring to the address of this callable.
	 **/
	AddressPar getLabel();
}
