package cz.zcu.exceptions;

public class UnknownSymbolException extends CompilerException {
	public UnknownSymbolException(String message) {
		super(String.format("Symbol not found for scope: %s", message));
	}
}
