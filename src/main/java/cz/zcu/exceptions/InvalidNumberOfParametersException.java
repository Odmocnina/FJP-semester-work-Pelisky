package cz.zcu.exceptions;

/********************************************
 * Exception thrown when an operator, function or procedure gets a wrong number of parameters.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class InvalidNumberOfParametersException extends CompilerException {

	/**
	 * Creates a new exception with the expected and actual number of parameters.
	 *
	 * @param message  what the parameters were given to, e.g. {@code Operator '!'}
	 * @param expected description of the expected number of parameters, e.g. {@code one} or {@code nonzero}
	 * @param got      actual number of parameters
	 **/
	public InvalidNumberOfParametersException(String message, String expected, int got) {
		super(String.format("%s: Invalid number of parameters. Expected %s, got %d", message, expected, got));
	}
}
