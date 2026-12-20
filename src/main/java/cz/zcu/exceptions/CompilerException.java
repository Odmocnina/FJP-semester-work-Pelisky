package cz.zcu.exceptions;

/**
 * Base class for exceptions thrown by the compiler.
 * Used to distinguish errors in compiler's code from errors in the compiled source code.
 */
public class CompilerException extends RuntimeException {
	public CompilerException(String message) {
		super(message);
	}
}
