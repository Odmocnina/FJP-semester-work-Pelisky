package cz.zcu.exceptions;

public class VariableRedeclarationException extends CompilerException {
	public VariableRedeclarationException(String message) {
		super(String.format("The variable has already been declared in this scope: %s\n", message));
	}
}
