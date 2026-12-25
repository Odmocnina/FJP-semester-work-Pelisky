package cz.zcu.exceptions;

/********************************************
 * Exception thrown when a variable, constant or array is initialized with an invalid value.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class InvalidInitializerException extends CompilerException {

	/**
	 * Creates a new exception with the given message.
	 *
	 * @param message description of the error
	 **/
	public InvalidInitializerException(String message) {
		super(message);
	}
}
