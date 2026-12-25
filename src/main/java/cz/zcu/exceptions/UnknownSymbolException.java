package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the compiled code uses a symbol that does not exist
 * in the current scope or any of its parent scopes.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class UnknownSymbolException extends CompilerException {

	/**
	 * Creates a new exception for the given symbol.
	 *
	 * @param message name of the symbol, added to the end of the error message
	 **/
	public UnknownSymbolException(String message) {
		super(String.format("Symbol not found for scope: %s", message));
	}
}
