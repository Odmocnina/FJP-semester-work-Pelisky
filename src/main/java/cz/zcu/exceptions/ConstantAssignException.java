package cz.zcu.exceptions;

public class ConstantAssignException extends CompilerException {
    public ConstantAssignException(String message) {
        super(String.format("Tried to assign to a constant: %s", message));
    }
}
