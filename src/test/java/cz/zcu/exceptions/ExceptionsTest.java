package cz.zcu.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the messages of all compiler exceptions.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class ExceptionsTest {

    private static void check(RuntimeException e, String... parts) {
        for (String part : parts) {
            assertTrue(e.getMessage().contains(part), e.getMessage());
        }
    }

    @Test
    void symbolErrors() {
        check(new ConstantAssign("MAX"), "constant", "MAX");
        check(new TakenIdentifier("a"), "already taken", "a");
        check(new UnknownSymbol("x"), "not found", "x");
        check(new VariableRedeclaration("v"), "already been declared", "v");
        check(new UnknownType("v", "float"), "float", "v");
    }

    @Test
    void typeAndParameterErrors() {
        check(new TypeMismatch("INT", "BOOL"), "INT", "BOOL");
        check(new IncorrectNumberOfAruguments("f"), "Incorrect number", "f");
        check(new InvalidNumberOfParameters("Operator '<'", "2", 3), "Operator '<'", "Expected 2", "got 3");
        check(new IncorrectOperatorException("bad op"), "bad op");
    }

    @Test
    void otherErrors() {
        check(new InvalidInitializerException("init"), "init");
        check(new MisplacedReturnException(), "outside of a function");
        check(new NotConstexprException("x"), "compile time", "x");
        check(new NotImplemented("feature"), "Not implemented", "feature");
        check(new StringVariableException(), "constants");
    }

}
