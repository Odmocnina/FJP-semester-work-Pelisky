package cz.zcu.ast.nodes;


import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.IncorrectOperatorException;
import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/**
 * Class representing an assignment node for an array in the AST
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 **/
public class ArrayAssignNode extends AssignNode {

	private IAstNodeExpression offset;

	/**
	 * Creates a new assignment node with the given identifier name and expression.
	 *
	 * @param identifierName the name of the variable being assigned to
	 * @param expression     the expression being assigned to the variable
	 * @param offset     offset into the array indicating where to place the result of the expression
	 **/
	public ArrayAssignNode(String identifierName, IAstNodeExpression expression, IAstNodeExpression offset) {
		super(identifierName, expression);
		this.offset = offset;
	}

	/**
	 * Analyzes the assignment node by analyzing the expression on the right side of the assignment
	 * as well as the offset into the array.
	 *
	 * @param tableOfCurrentScope the current scope for analysis
	 * @throws Exception if an error occurs during analysis
	 **/
	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		super.analyze(tableOfCurrentScope);
		this.offset.analyze(tableOfCurrentScope);

		Symbol symbol = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.identifierName);
		// symbol cannot be null due to parent check
		if (symbol.stype() != Symbol.SymbolType.ARRAY) {
			throw new IncorrectOperatorException("Only arrays can be assigned to");
		}

		if (offset.getExpressionResultType() != Symbol.VarType.INT) {
			throw new TypeMismatchException(Symbol.VarType.INT.name(), this.offset.getExpressionResultType().name());
		}

		if (symbol.vtype() != expression.getExpressionResultType()) {
			throw new TypeMismatchException(symbol.vtype().name(), expression.getExpressionResultType().name());
		}

		// TODO: check offset
	}

	/**
	 * Generates code for the assignment node by generating code for the expression on the right side of the assignment.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return List of instructions
	 **/
	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		// generate code for the expression on the right side of the assignment
		var s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.identifierName);
		if (this.offset instanceof IntegerNode i) {
			int offset = i.value;
			var instr = new ArrayList<>(expression.generate(tableOfCurrentScope));
			instr.add(new StoreInstruction(0, s.address()+offset));
			return instr;
		} else {
			var instr = new ArrayList<>(expression.generate(tableOfCurrentScope));
			instr.add(new LitInstruction(0)); // level for DLOD
			instr.add(new LitInstruction(s.address()));
			instr.addAll(this.offset.generate(tableOfCurrentScope));
			instr.add(new OperationInstruction(OperationPar.OPS.ADD)); // final address for DLOD
			instr.add(new DStorInstruction());
			return instr;
		}

	}
}
