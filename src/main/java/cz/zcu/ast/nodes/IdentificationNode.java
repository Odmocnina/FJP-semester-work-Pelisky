package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LodInstruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.UnknownSymbolException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents an identification node in the abstract syntax tree (AST).
 * This node contains the name of a variable or function. - this should just be variables only
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class IdentificationNode implements IAstNodeExpression {

    /** name of variable/function **/
    public String name;

	/** symbol the name is bound to, set in analyze so that the scope is not needed later **/
	private Symbol symbol;

    /**
     * Creates a new identification node with the given name.
     *
     * @param name the name of the variable or function
     **/
    public IdentificationNode(String name) {
        this.name = name;
    }

    /**
     * Analyzes the identification node by checking if the variable or function with the given name exists in the
     * current scope.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		var thissym = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);
		if (thissym == null) {
			throw new UnknownSymbolException(this.name);
		}
		this.symbol = thissym;
    }

    /**
	 * Generates code for the identification node. Since an identification node does not have any specific code
	 * generation requirements, this method is empty.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return list of instructions that of identification
	 **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);

        // in case of constant give the value
        if (s.stype() == Symbol.SymbolType.CONSTANT) {
            return s.value().generate(SymbolTable.GLOBAL_SCOPE);
        } else if (s.stype() == Symbol.SymbolType.ARRAY) {
			var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
			for (int i = 0; i < ((IntegerNode)s.value()).value; i++) {
				instr.add(new LodInstruction(s.address()+i));
			}
			return instr;
		}

		return List.of(new LodInstruction(s));
    }

	/**
	 * Returns the type of the symbol. Arrays used directly by their name are treated as strings.
	 * Can only be called after analyze.
	 *
	 * @return {@code STR} for arrays and constant int arrays, otherwise the type of the symbol
	 **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		// raw use of arrays of ints results in a string
		if (this.symbol.stype() == Symbol.SymbolType.ARRAY ||
				((this.symbol.stype() == Symbol.SymbolType.CONSTANT) && (this.symbol.value() instanceof IAstNodeArrayLit) && (this.symbol.vtype() == Symbol.VarType.INT))) {
			return Symbol.VarType.STR;
		}
		return this.symbol.vtype();
	}

	/**
	 * Returns the symbol that this node is bound to.
	 * The returned symbol must only be read, never modified!
	 *
	 * @return symbol bound to this node
	 * @throws RuntimeException if the node has not been analyzed yet
	 **/
	public Symbol getSymbol() {
		if (this.symbol == null) {
			throw new RuntimeException("ID node symbol required before analysis");
		}
		return this.symbol;
	}

	/**
	 * Evaluates the identifier at compile time, which is only possible for constants.
	 *
	 * @param scope scope in which the value of the constant is evaluated
	 * @return value of the constant
	 * @throws NotConstexprException if the value cannot be determined at compile time
	 **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		if (this.symbol.stype() == Symbol.SymbolType.CONSTANT) {
			if (this.symbol.value() instanceof IAstNodeExpression e) {
				return e.getResult(scope);
			}
		}
		return IAstNodeExpression.super.getResult(scope);
	}
}
