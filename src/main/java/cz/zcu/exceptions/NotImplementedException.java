package cz.zcu.exceptions;

public class NotImplementedException extends CompilerException {
	public NotImplementedException(String name) {
		super(String.format("Not implemented: %s", name));
	}
}
