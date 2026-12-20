package cz.zcu.exceptions;

public class NonScalarException extends CompilerException {
	public NonScalarException(String location) {
		super("Non-scalar types are not allowed in " + location);
	}
}
