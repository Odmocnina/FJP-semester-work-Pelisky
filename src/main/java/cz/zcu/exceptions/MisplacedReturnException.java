package cz.zcu.exceptions;

public class MisplacedReturnException extends RuntimeException {
	public MisplacedReturnException() {
		super("Return statement outside of a function");
	}
}
