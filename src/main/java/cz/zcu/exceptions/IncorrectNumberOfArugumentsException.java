package cz.zcu.exceptions;

/********************************************
 * Exception thrown when a procedure, function or array is used with a wrong number of arguments.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class IncorrectNumberOfArugumentsException extends CompilerException {

    /**
     * Creates a new exception with the given details.
     *
     * @param message details of the error, added to the end of the error message
     **/
    public IncorrectNumberOfArugumentsException(String message) {
        super(String.format("Incorrect number of parameters in the procedure/function/array: %s", message));
    }
}
