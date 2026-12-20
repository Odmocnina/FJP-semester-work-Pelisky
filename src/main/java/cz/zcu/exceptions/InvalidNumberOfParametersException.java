package cz.zcu.exceptions;

public class InvalidNumberOfParametersException extends CompilerException {
	public InvalidNumberOfParametersException(String message, String expected, int got) {
		super(String.format("%s: Invalid number of parameters. Expected %s, got %d", message, expected, got));
	}
}
