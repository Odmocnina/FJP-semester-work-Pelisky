package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the compiled code uses a feature that the compiler does not support yet.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class NotImplementedException extends CompilerException {

	/**
	 * Creates a new exception for the given feature.
	 *
	 * @param name name or description of the feature that is not implemented
	 **/
	public NotImplementedException(String name) {
		super(String.format("Not implemented: %s", name));
	}
}
