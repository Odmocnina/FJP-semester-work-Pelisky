package cz.zcu.exceptions;

public class NotCallableException extends CompilerException {
	public NotCallableException(String name) {
		super(name + "is not a procedure or function");
	}
}
