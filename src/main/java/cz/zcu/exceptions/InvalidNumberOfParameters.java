package cz.zcu.exceptions;

public class InvalidNumberOfParameters extends RuntimeException {
	public InvalidNumberOfParameters(String message, String expected, int got) {
		super(String.format("%s: Invalid number of parameters. Expected %s, got %d", message, expected, got));
	}
}
