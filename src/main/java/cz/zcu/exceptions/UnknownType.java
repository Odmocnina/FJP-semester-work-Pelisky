package cz.zcu.exceptions;

public class UnknownType extends RuntimeException {
	public UnknownType(String symbolname, String typename) {
		super(String.format("Unknown type '%s' for symbol '%s'\n", typename, symbolname));
	}
}
