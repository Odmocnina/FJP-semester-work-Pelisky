package cz.zcu.exceptions;

/********************************************
 * Exception thrown when a return statement is used outside of a function.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class MisplacedReturnException extends CompilerException {

	/**
	 * Creates a new exception with a fixed error message.
	 **/
	public MisplacedReturnException() {
		super("Return statement outside of a function");
	}
}
