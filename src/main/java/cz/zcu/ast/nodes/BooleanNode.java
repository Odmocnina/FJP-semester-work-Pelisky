package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.List;

/********************************************
 * Represents a boolean node in the abstract syntax tree (AST).
 * This node contains a boolean value.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class BooleanNode implements IAstNodeExpression {

    /** the boolean value of the BooleanNode **/
    public boolean value;

    /**
     * Creates a new BooleanNode with the given boolean value.
     *
     * @param value the boolean value for this node
     **/
    public BooleanNode(boolean value) {
        this.value = value;
    }

    /**
     * Analyzes the boolean node.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {

    }

    /**
	 * Generates code for the boolean node.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return
	 **/
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        // insert to the stack depending on if the boolean value is 0 or 1
        return List.of(new LitInstruction(this.value ? 1 : 0));
    }

    /**
     * Gets the type of the result expression
     *
     * @return type of the result of the expression
     **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		return Symbol.VarType.BOOL;
	}

    /**
     * Returns the result of the expression
     *
     * @param scope scope where the expression is done
     * @return the result of the expression
     * @throws NotConstexprException not used here, just for polymorphism
     **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		return new ExpressionResult(this.value);
	}
}
