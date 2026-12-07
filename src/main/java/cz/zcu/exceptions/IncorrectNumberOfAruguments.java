package cz.zcu.exceptions;

public class IncorrectNumberOfAruguments extends RuntimeException {
    public IncorrectNumberOfAruguments(String message) {
        super(String.format("Incorrect number of parameters in the procedure/function/array: %s", message));
    }
}
