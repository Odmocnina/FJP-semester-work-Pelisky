package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.exceptions.NotImplemented;
import cz.zcu.exceptions.TypeMismatch;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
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
     * Returns the number of initializer elements in the literal.
     *
     * @return Number of elements in the literal
     */
    public int getSize() {
        return elements.size();
    }
    /**
     * Checks that all elements are of the same type
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws TypeMismatch When the array would be heterogenous
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws TypeMismatch {
        // TODO: extract into helper
        if ((elements.size() > 1)) {
            var values = elements.stream().map(IAstNodeExpression::getExpressionResultType).distinct().toList();
            if (values.size() > 1) {
                throw new TypeMismatch(values.getFirst().name(), values.getLast().name());
            }
        }
    }

    /**
     * Not implemented yet.
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return never returns, arrays are not generated yet
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        var ints = new ArrayList<Instruction<? extends Instruction.Par>>();
        for (IAstNodeExpression element : elements) {
//            if (!SemanticHelper.isCompileTimeConstant(element)) {
            if (element instanceof IntegerNode || element instanceof RealNode || element instanceof BooleanNode) {
                var tmp = element.generate(tableOfCurrentScope);
                if (tmp.size() != 1) {
                    throw new RuntimeException("Literal nodes produced more than one instruction (this shouldn't happen)");
                }
                ints.add(tmp.getFirst());
            } else {
                throw new NotImplemented("Only literal types are currently supported in array initializers");
            }
        }
        return ints;
    }

    /**
     * Returns the type of the array's contents.
     *
     * @return {@code Symbol.VarType.ARRAY}
     **/
    @Override
    public Symbol.VarType getExpressionResultType() {
        return isEmpty() ? Symbol.VarType.VOID : elements.getFirst().getExpressionResultType();
    }
}