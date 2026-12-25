package cz.zcu.utils;

import cz.zcu.ast.nodes.*;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the semantic helper functions.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class SemanticHelperTest {

    @Test
    void literalsAndOperationsAreConstant() {
        assertTrue(SemanticHelper.isCompileTimeConstant(new IntegerNode(1)));
        assertTrue(SemanticHelper.isCompileTimeConstant(new UnaryMinusNode(new RealNode(1.0))));
        assertTrue(SemanticHelper.isCompileTimeConstant(
                new OperationNode("+", new ArrayList<>(List.of(new IntegerNode(1), new IntegerNode(2))))));
    }

    @Test
    void variablesAndCallsAreNotConstant() {
        assertFalse(SemanticHelper.isCompileTimeConstant(new IdentificationNode(TestCompiler.unique("v"))));
        assertFalse(SemanticHelper.isCompileTimeConstant(new CallNode("f", new ArrayList<>())));
    }

    @Test
    void globalConstantIsConstant() {
        String name = TestCompiler.unique("K");
        SymbolTable.SYMBOL_TABLE.putSymbol(SymbolTable.GLOBAL_SCOPE,
                new Symbol(name, Symbol.SymbolType.CONSTANT, Symbol.VarType.INT, -1, new IntegerNode(3)));
        assertTrue(SemanticHelper.isCompileTimeConstant(new IdentificationNode(name)));
    }

    @Test
    void builtIns() {
        assertTrue(SemanticHelper.isBuiltIn("writeln"));
        assertTrue(SemanticHelper.isBuiltIn("READ"));
        assertFalse(SemanticHelper.isBuiltIn("print"));
    }

}
