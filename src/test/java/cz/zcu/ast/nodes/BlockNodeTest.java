package cz.zcu.ast.nodes;

import cz.zcu.testutil.TestCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of the block node.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class BlockNodeTest {

    @Test
    void declarationsAreMovedToTheTop() throws Exception {
        var block = new BlockNode();
        var first = new VarDeclNode("int", "a", new IntegerNode(1));
        var write = new CallNode("writeln", new ArrayList<>(List.of(new IntegerNode(5))));
        var second = new VarDeclNode("int", "b", new IntegerNode(2));
        block.statements.addAll(List.of(first, write, second));
        block.analyze(TestCompiler.freshScope());
        assertEquals(List.of(first, second, write), block.statements);
        TestCompiler.resetScopes();
    }

    @Test
    void allocatesVariablesAndTemporaries() throws Exception {
        var block = new BlockNode();
        block.statements.add(new VarDeclNode("int", "a", null));
        var scope = TestCompiler.freshScope();
        block.analyze(scope);
        String code = TestCompiler.emit(block.generate(scope));
        int size = 1 + BlockNode.BUILTIN_TEMP_VARS_COUNT;
        assertTrue(code.startsWith("INT 0 " + size + "\n"), code);
        assertTrue(code.endsWith("INT 0 -" + size + "\n"), code);
        TestCompiler.resetScopes();
    }

    @Test
    void noTemporariesOutsideOfBlock() {
        assertThrows(IllegalStateException.class, BlockNode::getFrameTempAddress);
    }

}
