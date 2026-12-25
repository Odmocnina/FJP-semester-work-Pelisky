package cz.zcu.ast;

import cz.zcu.ast.nodes.*;
import cz.zcu.testutil.TestCompiler;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests that the ASTBuilder creates the right nodes from the source code.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class ASTBuilderTest {

    private static BlockNode codeOf(String statements) {
        var program = assertInstanceOf(ProgramNode.class, TestCompiler.parse(TestCompiler.program(statements)));
        return assertInstanceOf(BlockNode.class, program.codeBlock);
    }

    @Test
    void programNodeHasNameAndEmptyBlocks() {
        var program = assertInstanceOf(ProgramNode.class, TestCompiler.parse("Program Demo;\nCode {\n}\n"));
        assertEquals("Demo", program.programName);
        assertTrue(program.constants.isEmpty());
        assertTrue(program.procedures.isEmpty());
        assertTrue(program.functions.isEmpty());
    }

    @Test
    void variableDeclaration() {
        var decl = assertInstanceOf(VarDeclNode.class, codeOf("var int a := 5;").statements.getFirst());
        assertEquals("int", decl.type);
        assertEquals("a", decl.name);
        assertEquals(5, assertInstanceOf(IntegerNode.class, decl.expression).value);
    }

    @Test
    void prefixOperatorAndMinus() {
        var block = codeOf("var int a := +(1, 2);\nvar int b := -(4, 3);\nvar int c := -7;");
        var plus = assertInstanceOf(OperationNode.class, ((VarDeclNode) block.statements.get(0)).expression);
        assertEquals("+", plus.operator);
        assertEquals(2, plus.operands.size());
        var minus = assertInstanceOf(OperationNode.class, ((VarDeclNode) block.statements.get(1)).expression);
        assertEquals("-", minus.operator);
        assertInstanceOf(UnaryMinusNode.class, ((VarDeclNode) block.statements.get(2)).expression);
    }

    @Test
    void callAndAssignStatements() {
        var block = codeOf("var array-int-2 a := [1, 2];\na[0] := 3;\nwriteln(a[1]);");
        assertInstanceOf(ArrayAssignNode.class, block.statements.get(1));
        var call = assertInstanceOf(CallNode.class, block.statements.get(2));
        assertEquals("writeln", call.identifierName);
        assertInstanceOf(ArrayUseNode.class, call.arguments.getFirst());
    }

    @Test
    void stringLiteralWithoutQuotes() {
        var program = assertInstanceOf(ProgramNode.class,
                TestCompiler.parse("Program S;\nConst {\n str TEXT := \"ahoj\";\n}\nCode {\n}\n"));
        var text = assertInstanceOf(StringNode.class, program.constants.getFirst().expression);
        assertEquals("ahoj", text.value);
    }

    @Test
    void tooLargeIntegerIsRejected() {
        assertThrows(ParseCancellationException.class, () -> codeOf("var int a := 99999999999;"));
    }

}
