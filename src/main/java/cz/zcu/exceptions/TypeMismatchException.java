package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the type of an expression differs from the expected type.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class TypeMismatchException extends CompilerException {

	/**
	 * Creates a new exception with the expected and actual type.
	 *
	 * @param expected name of the expected type
	 * @param real     name of the actual type
	 **/
	public TypeMismatchException(String expected, String real) {
		super(String.format("Parameters of expression did not have matching types (expected: '%s', got: '%s')\n", expected, real));
	}
}
