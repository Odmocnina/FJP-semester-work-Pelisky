package cz.zcu.exceptions;

public class TakenIdentifier extends RuntimeException {
    public TakenIdentifier(String message) {
        super(String.format("Identifier is already taken: %s", message));
    }
}
