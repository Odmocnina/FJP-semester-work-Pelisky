package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.List;

/********************************************
 * Represents an integer node in the abstract syntax tree (AST).
 * This node contains an integer value.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class IntegerNode implements IAstNodeExpression {

    /** the number value of the Integer **/
    public int value;

    /**
     * Creates a new IntegerNode with the given integer value.
     *
     * @param value the integer value for this node
     **/
    public IntegerNode(int value) {
        this.value = value;
    }

    /**
     * Analyzes the integer node.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {

    }

    /**
	 * Generates code for the integer node.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return The literal value
	 **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		return List.of(new LitInstruction(this.value));
    }

    /**
     * Returns the type of the expression result.
     *
     * @return always {@code INT}
     **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		return Symbol.VarType.INT;
	}

    /**
     * Returns the value of the integer, which is always known at compile time.
     *
     * @param scope not used, the value does not depend on the scope
     * @return result with the integer value
     **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) {
		return new ExpressionResult(this.value);
	}
}