package cz.zcu.exceptions;

public class NotConstexprException extends RuntimeException {
	public NotConstexprException(String message) {
		super("Statement cannot be evaluated at compile time: " + message);
	}
}
