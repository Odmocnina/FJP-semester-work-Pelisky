package cz.zcu.exceptions;

/********************************************
 * Exception thrown when a symbol is declared with a type that does not exist.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class UnknownTypeException extends CompilerException {

	/**
	 * Creates a new exception for the given symbol and its type.
	 *
	 * @param symbolname name of the symbol
	 * @param typename   name of the unknown type
	 **/
	public UnknownTypeException(String symbolname, String typename) {
		super(String.format("Unknown type '%s' for symbol '%s'\n", typename, symbolname));
	}
}
