package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the compiled code tries to call something that is not a procedure or function.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class NotCallableException extends CompilerException {

	/**
	 * Creates a new exception for the given symbol.
	 *
	 * @param name name of the symbol that cannot be called
	 **/
	public NotCallableException(String name) {
		super(name + "is not a procedure or function");
	}
}
