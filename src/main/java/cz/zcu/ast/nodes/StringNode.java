package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.NotImplemented;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/********************************************
 * Represents a string node in the abstract syntax tree (AST).
 * This node contains a string value.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class StringNode implements IAstNodeArrayLit {

	/**
	 * the string value of this node
	 **/
	public String value;

	/**
	 * Creates a new string node with the given value.
	 *
	 * @param value the string value for this node
	 **/
	public StringNode(String value) {
		this.value = value;
	}

	/**
	 * Analyzes the string node. Since a string node does not have any specific analysis requirements, this method is
	 * empty.
	 *
	 * @param tableOfCurrentScope the current scope for analysis
	 * @throws Exception if an error occurs during analysis
	 **/
	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {

	}

	/**
	 * Generates code for the string node. Since a string node does not have any specific code generation requirements,
	 * this method is empty.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return List of instructions
	 **/
	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
		for (var c : this.value.toCharArray()) {
			instr.add(new LitInstruction(c));
		}
		return instr;
	}

	@Override
	public int getSize() {
		return value.length();
	}

	@Override
	public List<IAstNodeExpression> getElements() {
		var instr = new ArrayList<IAstNodeExpression>();
		for (var c : this.value.toCharArray()) {
			instr.add(new IntegerNode(c));
		}
		return Collections.unmodifiableList(instr);
	}

	@Override
	public Symbol.VarType getExpressionResultType() {
		return isEmpty() ? Symbol.VarType.VOID : Symbol.VarType.INT;
	}

	@Override
	public ExpressionResult getResult() throws NotConstexprException {
		return new ExpressionResult(this.value);
	}
}