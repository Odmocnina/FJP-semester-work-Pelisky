package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.List;

/********************************************
 * Represents an array literal in the abstract syntax tree (AST), e.g. [1, 2, 3] or an empty [].
 * This node only holds the element expressions; the type and length of the array come from the declaration
 * (e.g. array-int-5) and are checked during analysis.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class ArrayLiteralNode implements IAstNodeExpression {

    /** values inside the [], empty list for [] **/
    public List<IAstNodeExpression> elements;

    /**
     * Creates a new array literal node with the given elements.
     *
     * @param elements the expressions inside the brackets, empty list for []
     **/
    public ArrayLiteralNode(List<IAstNodeExpression> elements) {
        this.elements = elements;
    }

    /**
     * Returns true if the literal is an empty [] (array declared without initial values).
     *
     * @return true if there are no elements
     **/
    public boolean isEmpty() {
        return elements.isEmpty();
    }

    /**
     * Not implemented yet.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception always, arrays are not analyzed yet
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        // TODO: check element types against the array type and the element count against the array length
        throw new UnsupportedOperationException("Array literals are not analyzed yet");
    }

    /**
     * Not implemented yet.
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return never returns, arrays are not generated yet
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        // TODO: generate code storing the elements into the array memory
        throw new UnsupportedOperationException("Array literals are not generated yet");
    }

    /**
     * Not implemented yet.
     *
     * @return never returns, arrays have no result type yet
     **/
    @Override
    public Symbol.VarType getExpressionResultType() {
        // TODO: return the array type once Symbol.VarType supports arrays
        throw new UnsupportedOperationException("Array literals have no result type yet");
    }
}