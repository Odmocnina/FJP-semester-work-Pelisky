package cz.zcu.exceptions;

public class MisplacedReturnException extends CompilerException {
	public MisplacedReturnException() {
		super("Return statement outside of a function");
	}
}
