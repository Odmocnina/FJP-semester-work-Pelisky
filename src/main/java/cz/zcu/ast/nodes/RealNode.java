package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.Constants;

import java.util.List;

/********************************************
 * Represents a program node in the abstract syntax tree (AST).
 * This node contains real value.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class RealNode implements IAstNodeExpression {

    /** the number value of the Real number **/
    public double value;

    /**
     * Creates a new RealNode with the given double value.
     *
     * @param value the double value for this node
     **/
    public RealNode(double value) {
        this.value = value;
    }

    /**
     * Analyzes the real node. Checks its validity in the current scope.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
    }

    /**
	 * Generates code for the real node. Scales
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return instructions of the real number
	 **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		int scaledValue = (int) Math.round(value * Constants.REAL_NUMBERS_SCALE);
        return List.of(new LitInstruction(scaledValue));
    }

    /**
     * Returns the type of the expression result.
     *
     * @return always {@code REAL}
     **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		return Symbol.VarType.REAL;
	}

    /**
     * Returns the value of the number, which is always known at compile time.
     *
     * @param scope not used, the value does not depend on the scope
     * @return result with the original (unscaled) value
     * @throws NotConstexprException never thrown here, declared only because of the overridden method
     **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		return new ExpressionResult(value);
	}
}