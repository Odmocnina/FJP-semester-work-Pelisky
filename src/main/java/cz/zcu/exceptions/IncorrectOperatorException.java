package cz.zcu.exceptions;

/********************************************
 * Exception thrown when an operator is used on something it does not support,
 * for example an array subscript on a variable that is not an array.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class IncorrectOperatorException extends CompilerException {

	/**
	 * Creates a new exception with the given message.
	 *
	 * @param message description of the error
	 **/
	public IncorrectOperatorException(String message) {
		super(message);
	}
}
