package cz.zcu.exceptions;

/********************************************
 * Exception thrown when a non-scalar type (e.g. an array or a string) is used where only scalar types are allowed.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class NonScalarException extends CompilerException {

	/**
	 * Creates a new exception for the given place in the code.
	 *
	 * @param location where the type was used, e.g. {@code return values of functions}
	 **/
	public NonScalarException(String location) {
		super("Non-scalar types are not allowed in " + location);
	}
}
