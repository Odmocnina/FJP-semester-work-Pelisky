package cz.zcu.exceptions;

public class TypeMismatchException extends CompilerException {
	public TypeMismatchException(String expected, String real) {
		super(String.format("Parameters of expression did not have matching types (expected: '%s', got: '%s')\n", expected, real));
	}
}
