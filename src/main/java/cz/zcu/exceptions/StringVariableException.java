package cz.zcu.exceptions;

public class StringVariableException extends CompilerException {
	public StringVariableException() {
		super("Strings can only be declared as constants");
	}
}
