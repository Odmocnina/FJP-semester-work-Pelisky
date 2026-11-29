package cz.zcu.exceptions;

public class ConstantAssign extends RuntimeException {
    public ConstantAssign(String message) {
        super(String.format("Tried to assign to a constant: %s", message));
    }
}
