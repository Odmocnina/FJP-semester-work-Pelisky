package cz.zcu.exceptions;

public class UnknownTypeException extends CompilerException {
	public UnknownTypeException(String symbolname, String typename) {
		super(String.format("Unknown type '%s' for symbol '%s'\n", typename, symbolname));
	}
}
