package cz.zcu.exceptions;

/********************************************
 * Exception thrown when a name is declared more than once in the same scope.
 * Used for variables, parameters, procedures and functions.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class VariableRedeclarationException extends CompilerException {

	/**
	 * Creates a new exception for the given name.
	 *
	 * @param message name that has already been declared, added to the end of the error message
	 **/
	public VariableRedeclarationException(String message) {
		super(String.format("The variable has already been declared in this scope: %s\n", message));
	}
}
