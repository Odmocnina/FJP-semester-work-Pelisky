package cz.zcu.exceptions;

/********************************************
 * Base class for exceptions thrown by the compiler.
 * Used to distinguish errors in compiler's code from errors in the compiled source code.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class CompilerException extends RuntimeException {

	/**
	 * Creates a new exception with the given message.
	 *
	 * @param message description of the error
	 **/
	public CompilerException(String message) {
		super(message);
	}
}
