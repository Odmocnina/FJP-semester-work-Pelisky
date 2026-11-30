package cz.zcu.exceptions;

public class TypeMismatch extends RuntimeException {
	public TypeMismatch(String expected, String real) {
		super(String.format("Parameters of expression did not have matching types (expected: '%s', got: '%s')\n", expected, real));
	}
}
