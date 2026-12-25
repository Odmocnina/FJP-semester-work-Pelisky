package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Special case of an operator that produces values suitable for arrays.
 * This is a node just for one operator so we can hardcode the is* checks in the parent class.
 */
public class ConcatenationNode extends OperationNode implements IAstNodeArrayLit {

	/**
	 * Creates a new concatenation node with the given list of operands.
	 * (Operator is always ".")
	 *
	 * @param operands the list of operands for this operation node
	 **/
	public ConcatenationNode(List<IAstNodeExpression> operands) {
		super(".", operands);
	}

	/**
	 * Returns the total number of elements of all operands.
	 * Arrays and strings count with their whole length, scalars count as one element.
	 * Can only be called after analyze.
	 *
	 * @return number of elements after the concatenation
	 **/
	@Override
	public int getSize() {
		return this.operands.stream().mapToInt(node -> {
			if (node instanceof IAstNodeArrayLit arrlit) {
				return arrlit.getSize();
			} else {
				if (node instanceof IdentificationNode id) {
					if (id.getSymbol().stype() == Symbol.SymbolType.ARRAY) {
						return ((IntegerNode) id.getSymbol().value()).value;
					} else if (id.getSymbol().vtype() == Symbol.VarType.STR) {
						return ((StringNode) id.getSymbol().value()).value.length();
					} else {
						return 1; // all others are scalars
					}
				} else {
					// expressions are normally just size 1
					return 1;
				}
			}
		}).sum();
	}

	/**
	 * Not supported for concatenation.
	 *
	 * @return never returns normally
	 * @throws NotImplementedException always
	 **/
	@Override
	public List<IAstNodeExpression> getElements() {
		throw new NotImplementedException("Getting elements from a concat node");
	}

	/**
	 * Returns the type of the first operand, analyze checks that all operands have the same type.
	 *
	 * @return type of the concatenated values
	 **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		// should be analyzed first
		return operands.getFirst().getExpressionResultType();
	}

	/**
	 * Analyzes the operands and replaces those that can be evaluated at compile time with literals.
	 * Then performs the common checks of the parent class.
	 *
	 * @param tableOfCurrentScope the current scope for analysis
	 * @throws Exception if an error occurs during analysis
	 **/
	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		// optimize, required for correct operation
		for (int i = 0; i < operands.size(); i++) {
			var op = operands.get(i);
			op.analyze(tableOfCurrentScope);
			IAstNodeExpression tmp = op.optimize(tableOfCurrentScope);
			if (tmp != null) {
				operands.set(i , tmp);
			}
		}

		super.analyze(tableOfCurrentScope);
	}

	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
		for  (var operand : this.operands) {
			instr.addAll(operand.generate(tableOfCurrentScope));
		}
		return instr;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 **/
	@Override
	protected boolean isBinary() {
		return false;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 **/
	@Override
	protected boolean isComparator() {
		return false;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 **/
	@Override
	protected boolean isLogical() {
		return false;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 **/
	@Override
	protected boolean isNumeric() {
		return false;
	}

	/**
	 * Evaluates the concatenation at compile time by joining the string values of all operands.
	 *
	 * @param scope scope in which the operands are evaluated
	 * @return result with the joined string
	 * @throws NotConstexprException if one of the operands cannot be evaluated at compile time
	 **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		return new ExpressionResult(operands.stream().map(e -> e.getResult(scope)).map(ExpressionResult::str).collect(Collectors.joining()));
	}
}
