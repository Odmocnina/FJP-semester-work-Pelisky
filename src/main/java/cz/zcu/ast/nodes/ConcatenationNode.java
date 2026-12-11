package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.exceptions.NotImplemented;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/**
 * Special case of an operator that produces values suitable for arrays.
 * This is a node just for one operator so we can hardcode the is* checks in the parent class.
 */
public class ConcatenationNode extends OperationNode implements IAstNodeArrayLit {

	public List<IAstNodeArrayLit> operands;
	/**
	 * Creates a new concatenation node with the given list of operands.
	 * (Operator is always ".")
	 *
	 * @param operands the list of operands for this operation node
	 **/
	public ConcatenationNode(List<IAstNodeArrayLit> operands) {
		super(".", operands);
		this.operands = operands;
	}

	@Override
	public int getSize() {
		return this.operands.stream().mapToInt(IAstNodeArrayLit::getSize).sum();
	}

	@Override
	public List<IAstNodeExpression> getElements() {
		throw new NotImplemented("Getting elements from a concat node");
	}

	@Override
	public Symbol.VarType getExpressionResultType() {
		// should be analyzed first
		return operands.getFirst().getExpressionResultType();
	}

	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		super.analyze(tableOfCurrentScope);
	}

	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
		for  (IAstNodeArrayLit operand : this.operands) {
			instr.addAll(operand.generate(tableOfCurrentScope));
		}
		return instr;
	}

	/**
	 * Always returns true for this operator.
	 * @return {@code true}
	 */
	@Override
	protected boolean isBinary() {
		return true;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 */
	@Override
	protected boolean isComparator() {
		return false;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 */
	@Override
	protected boolean isLogical() {
		return false;
	}

	/**
	 * Always returns false for this operator.
	 * @return {@code false}
	 */
	@Override
	protected boolean isNumeric() {
		return false;
	}
}
