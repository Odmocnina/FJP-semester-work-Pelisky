package cz.zcu.ast.nodes;

import cz.zcu.exceptions.ConstantAssignException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.exceptions.UnknownSymbolException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the assignment node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class AssignNodeTest {

    @Test
    void unknownVariable() {
        var assign = new AssignNode("nope", new IntegerNode(1));
        assertThrows(UnknownSymbolException.class, () -> assign.analyze(TestCompiler.freshScope()));
    }

    @Test
    void constantCannotBeAssigned() {
        var scope = TestCompiler.freshScope();
        SymbolTable.SYMBOL_TABLE.putSymbol(scope, new Symbol("K", Symbol.SymbolType.CONSTANT, Symbol.VarType.INT, -1, new IntegerNode(1)));
        assertThrows(ConstantAssignException.class, () -> new AssignNode("K", new IntegerNode(2)).analyze(scope));
    }

    @Test
    void typeMustMatch() {
        var scope = TestCompiler.freshScope();
        SymbolTable.SYMBOL_TABLE.putLocalVariable(scope, "x", Symbol.VarType.INT);
        assertThrows(TypeMismatchException.class, () -> new AssignNode("x", new BooleanNode(true)).analyze(scope));
    }

    @Test
    void runtime() {
        assertEquals("7\n", TestCompiler.run(TestCompiler.program("var int x;\nx := 7;\nwriteln(x);")));
    }

}
