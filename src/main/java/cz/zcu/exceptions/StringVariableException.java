package cz.zcu.exceptions;

public class StringVariableException extends RuntimeException {
	public StringVariableException() {
		super("Strings can only be declared as constants");
	}
}
