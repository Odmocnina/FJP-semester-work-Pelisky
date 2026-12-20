package cz.zcu.exceptions;

public class TakenIdentifierException extends CompilerException {
    public TakenIdentifierException(String message) {
        super(String.format("Identifier is already taken: %s", message));
    }
}
