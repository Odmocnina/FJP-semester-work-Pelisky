package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the compiled code tries to assign a value to a constant.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class ConstantAssignException extends CompilerException {

    /**
     * Creates a new exception for an assignment to the given constant.
     *
     * @param message name of the constant, added to the end of the error message
     **/
    public ConstantAssignException(String message) {
        super(String.format("Tried to assign to a constant: %s", message));
    }
}
