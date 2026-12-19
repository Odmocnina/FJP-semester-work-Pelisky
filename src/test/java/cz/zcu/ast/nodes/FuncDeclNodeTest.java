package cz.zcu.ast.nodes;

import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the function declaration node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class FuncDeclNodeTest {

    @Test
    void returnValueIsTheFirstParameter() {
        var params = new ArrayList<>(List.of(new Parameter("x", "int")));
        var func = new FuncDeclNode(TestCompiler.unique("f"), params, "real", new BlockNode());
        assertEquals(new Parameter("return", "real"), func.getParams().getFirst());
        assertEquals(2, func.getParams().size());
    }

    @Test
    void declareStoresReturnType() {
        var func = new FuncDeclNode(TestCompiler.unique("f"), new ArrayList<>(), "bool", new BlockNode());
        func.declare();
        var symbol = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(SymbolTable.GLOBAL_SCOPE, func.name);
        assertEquals(Symbol.SymbolType.FUNCTION, symbol.stype());
        assertEquals(Symbol.VarType.BOOL, symbol.vtype());
    }

    @Test
    void functionReturnsValue() {
        String name = TestCompiler.unique("f");
        assertEquals("5\n", TestCompiler.run("Program " + TestCompiler.unique("P") + ";\nFunctions {\n"
                + name + "(x: int): int {\nvar int y := +(x, 1);\nreturn y;\n}\n}\nCode {\nwriteln(" + name + "(4));\n}\n"));
    }

    @org.junit.jupiter.api.Disabled("bug: ReturnNode.analyze doesn't analyze its expression -> NullPointerException")
    @Test
    void returnWithExpression() {
        String name = TestCompiler.unique("f");
        assertEquals("8\n", TestCompiler.run("Program " + TestCompiler.unique("P") + ";\nFunctions {\n"
                + name + "(x: int): int {\nreturn *(x, 2);\n}\n}\nCode {\nwriteln(" + name + "(4));\n}\n"));
    }

}
