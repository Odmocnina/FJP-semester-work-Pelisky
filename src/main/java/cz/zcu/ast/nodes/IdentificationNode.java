package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LodInstruction;
import cz.zcu.exceptions.UnknownSymbol;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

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

	// so we don't have to worry about scope later
	private Symbol.VarType varType;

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
			throw new UnknownSymbol(this.name);
		}
		this.varType = thissym.vtype();
    }

    /**
	 * Generates code for the identification node. Since an identification node does not have any specific code
	 * generation requirements, this method is empty.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return list of instructions that of idetification
	 **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);

        // in case of constant give the value
        if (s.stype() == Symbol.SymbolType.CONSTANT) {
            return s.value().generate(SymbolTable.GLOBAL_SCOPE);
        }

		return List.of(new LodInstruction(s));
    }

	@Override
	public Symbol.VarType getExpressionResultType() {
		return this.varType;
	}
}
