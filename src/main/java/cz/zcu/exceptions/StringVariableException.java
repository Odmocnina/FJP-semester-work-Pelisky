package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the compiled code tries to declare a string variable.
 * Strings can only be declared as constants.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class StringVariableException extends CompilerException {

	/**
	 * Creates a new exception with a fixed error message.
	 **/
	public StringVariableException() {
		super("Strings can only be declared as constants");
	}
}
