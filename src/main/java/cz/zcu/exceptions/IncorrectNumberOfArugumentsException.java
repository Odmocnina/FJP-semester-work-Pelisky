package cz.zcu.exceptions;

public class IncorrectNumberOfArugumentsException extends CompilerException {
    public IncorrectNumberOfArugumentsException(String message) {
        super(String.format("Incorrect number of parameters in the procedure/function/array: %s", message));
    }
}
