package cz.zcu.exceptions;

/********************************************
 * Exception thrown when an expression cannot be evaluated at compile time.
 * It does not always mean an error in the compiled code, for example the optimization
 * catches it and leaves the expression to be evaluated at runtime.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class NotConstexprException extends CompilerException {

	/**
	 * Creates a new exception with the given reason.
	 *
	 * @param message reason why the expression cannot be evaluated, added to the end of the error message
	 **/
	public NotConstexprException(String message) {
		super("Statement cannot be evaluated at compile time: " + message);
	}
}
