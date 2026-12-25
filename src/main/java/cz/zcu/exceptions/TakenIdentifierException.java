package cz.zcu.exceptions;

/********************************************
 * Exception thrown when the compiled code declares an identifier that is already used.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class TakenIdentifierException extends CompilerException {

    /**
     * Creates a new exception for the given identifier.
     *
     * @param message name of the identifier, added to the end of the error message
     **/
    public TakenIdentifierException(String message) {
        super(String.format("Identifier is already taken: %s", message));
    }
}
