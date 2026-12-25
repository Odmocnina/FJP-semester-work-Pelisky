package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.codegen.instructions.OperationInstruction;
import cz.zcu.codegen.instructions.OperationPar;
import cz.zcu.exceptions.InvalidNumberOfParametersException;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents an operation node in the abstract syntax tree (AST). This node contains an operator and a list of
 * parameters for the operations.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class OperationNode implements IAstNodeExpression {

	/**
	 * what operation is going to be done
	 **/
	public String operator;

	/**
	 * list of parameters for the operations
	 **/
	public List<IAstNodeExpression> operands;

	/**
	 * Creates a new operation node with the given operator and list of operands.
	 *
	 * @param operator the operator for this operation node
	 * @param operands the list of operands for this operation node
	 **/
	public OperationNode(String operator, List<IAstNodeExpression> operands) {
		this.operator = operator;
		this.operands = operands;
	}

	/**
	 * Analyzes the operation node by analyzing its operands.
	 *
	 * @param tableOfCurrentScope the current scope for analysis
	 * @throws Exception if an error occurs during analysis
	 **/
	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		// TODO: check for correct expression value types
		// check for invalid number of parameters
		for (IAstNode operand : operands) {
			operand.analyze(tableOfCurrentScope);
		}
		if (operands.isEmpty()) {
			throw new InvalidNumberOfParametersException(String.format("Operator '%s'", this.operator), "nonzero", 0);
		}

		var firstExprResult = operands.getFirst().getExpressionResultType();
		if (operator.equals("!")) {
			if (operands.size() != 1) {
				throw new InvalidNumberOfParametersException("Operator '!'", "one", operands.size());
			}
			if (operands.getFirst().getExpressionResultType() != Symbol.VarType.BOOL) {
				throw new TypeMismatchException(Symbol.VarType.BOOL.name(), operands.getFirst().getExpressionResultType().name());
			}
		} else if ((operands.size() == 1) && (!operator.equals("-")) || (isBinary() && operands.size() != 2)) {
			throw new InvalidNumberOfParametersException(String.format("Operator '%s'", this.operator), this.isBinary() ? "2" : "nonzero", operands.size());
		} else {
			// now, we have the correct number of parameters and we aren't checking the "!" operator
			if ((isComparator() || isNumeric()) && ((firstExprResult == Symbol.VarType.VOID) || (firstExprResult == Symbol.VarType.BOOL))) {
				throw new TypeMismatchException(Symbol.VarType.INT.name(), firstExprResult.name());
			} else if (isLogical() && firstExprResult != Symbol.VarType.BOOL) {
				throw new TypeMismatchException(Symbol.VarType.BOOL.name(), firstExprResult.name());
			}
		}
		// check that all operands have the same type
		if (operands.stream().map(IAstNodeExpression::getExpressionResultType).distinct().count() > 1) {
			// there must be at least two elements for this to happen so we can safely assume nonnulls
			// TODO: report the actual mismatched operands and not just the first two
			throw new TypeMismatchException(operands.get(0).getExpressionResultType().name(), operands.get(1).getExpressionResultType().name());
		}
	}

	/**
	 * Checks whether the operator is a comparison or logical one. These take exactly two operands,
	 * except for {@code !}, which takes one and is handled separately.
	 *
	 * @return {@code true} if the operator is a comparison or logical operator
	 **/
	protected boolean isBinary() {
		return isComparator() || isLogical();
	}

	/**
	 * Checks whether the operator compares values. Comparators take exactly two numeric operands.
	 *
	 * @return {@code true} if the operator is a comparator
	 **/
	protected boolean isComparator() {
		return operator.equals("=") || operator.equals("!=") || operator.equals("<") || operator.equals("<=") || operator.equals(">=") || operator.equals(">");
	}

	/**
	 * Checks whether the operator is arithmetic. These take two or more numeric operands,
	 * only {@code -} can also take one.
	 *
	 * @return {@code true} if the operator is arithmetic
	 **/
	protected boolean isNumeric() {
		return operator.equals("+") || operator.equals("-") || operator.equals("*") || operator.equals("/") || operator.equals("%");
	}

	/**
	 * Checks whether the operator is logical. These take two boolean operands, {@code !} takes only one.
	 *
	 * @return {@code true} if the operator is logical
	 **/
	protected boolean isLogical() {
		return operator.equals("&") || operator.equals("|") || operator.equals("!");
	}

	/**
	 * Generates code for the operation node by generating code for its operands.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return List of instructions representing the node in code
	 **/
	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		var instructions = new ArrayList<Instruction<? extends Instruction.Par>>();
		if (operands.size() == 1 && operator.equals("-")) {
			for (IAstNode operand : operands) {
				instructions.addAll(operand.generate(tableOfCurrentScope));
			}
			instructions.add(new OperationInstruction(OperationPar.OPS.UMIN));
		} else if (operator.equals("!") || operator.equals("&") || operator.equals("|")) {
			for (IAstNode operand : operands) {
				instructions.addAll(operand.generate(tableOfCurrentScope));
			}
			// TODO: allow numbers for these operators?
			switch (operator) {
				case "&" -> {
					instructions.add(new OperationInstruction(OperationPar.OPS.MUL));
					instructions.add(new LitInstruction(0));
					instructions.add(new OperationInstruction(OperationPar.OPS.MOR));
				}
				case "|" -> {
					instructions.add(new OperationInstruction(OperationPar.OPS.ADD));
					instructions.add(new LitInstruction(0));
					instructions.add(new OperationInstruction(OperationPar.OPS.MOR));
				}
				case "!" -> {
					instructions.add(new LitInstruction(0));
					instructions.add(new OperationInstruction(OperationPar.OPS.EQU));
				}
			}

		} else {
			var opin = new OperationInstruction(OperationPar.fromcharacter(operator));
			// For X operands, we need X-1 binary operations
			// interleave so intuitive ordering of operations is preserved
			instructions.addAll(operands.getFirst().generate(tableOfCurrentScope));
			// real division needs the first argument to be multiplied by the precision
			if (operator.equals("/") && getExpressionResultType() == Symbol.VarType.REAL) {
				instructions.add(new LitInstruction(Constants.REAL_NUMBERS_SCALE));
				instructions.add(new OperationInstruction(OperationPar.OPS.MUL));
			}
			instructions.addAll(operands.get(1).generate(tableOfCurrentScope));
			instructions.add(opin);
			for (int i = 2; i < operands.size(); i++) {
				if (operator.equals("/") && getExpressionResultType() == Symbol.VarType.REAL) {
					instructions.add(new LitInstruction(Constants.REAL_NUMBERS_SCALE));
					instructions.add(new OperationInstruction(OperationPar.OPS.MUL));
				}
				instructions.addAll(operands.get(i).generate(tableOfCurrentScope));
				instructions.add(opin);
			}
			// After mutliplication of reals, the result must be divided by the number of operands times the precision
			if (operator.equals("*") && getExpressionResultType() == Symbol.VarType.REAL) {
				instructions.add(
						new LitInstruction((int) Math.pow(Constants.REAL_NUMBERS_SCALE, this.operands.size() - 1)));
				instructions.add(new OperationInstruction(OperationPar.OPS.DIV));
			}
		}
		return instructions;
	}

	/**
	 * Returns the type of the result. Arithmetic operators keep the type of their operands,
	 * comparison and logical operators return a boolean.
	 *
	 * @return type of the expression result
	 * @throws RuntimeException if the operator is unknown
	 **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		return switch (operator) {
			// should already be analyzed and checked that all values are the same
			case "+", "-", "*", "/", "%" -> operands.getFirst().getExpressionResultType(); // int or real
			case "<", ">", "<=", ">=", "!=", "=", "&", "|", "!" -> Symbol.VarType.BOOL;
			default -> throw new RuntimeException("Unknown operator: " + operator);
		};
	}

	/**
	 * Evaluates the operation at compile time.
	 *
	 * @param scope scope in which the operands are evaluated
	 * @return result of the operation
	 * @throws NotConstexprException if an operand or the operator cannot be evaluated at compile time
	 **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		var exprs = this.operands.stream().map(e -> e.getResult(scope)).toList();
		var useInts = this.operands.getFirst().getExpressionResultType() == Symbol.VarType.INT;
		return switch (this.operator) {
			// Arithmetic
			case "+" -> ExpressionResult.calculateNumeric(exprs, Integer::sum, Double::sum, useInts);
			case "-" -> ExpressionResult.calculateNumeric(exprs, Math::subtractExact, (a, b) -> a - b, useInts);
			case "*" -> ExpressionResult.calculateNumeric(exprs, Math::multiplyExact, (a, b) -> a * b, useInts);
			case "/" -> ExpressionResult.calculateNumeric(exprs, (a, b) -> a / b, (a, b) -> a / b, useInts);

			// Comparison
			case "<" -> ExpressionResult.compare(exprs, c -> c < 0, useInts);
			case ">" -> ExpressionResult.compare(exprs, c -> c > 0, useInts);
			case "<=" -> ExpressionResult.compare(exprs, c -> c <= 0, useInts);
			case ">=" -> ExpressionResult.compare(exprs, c -> c >= 0, useInts);
			case "==" -> ExpressionResult.compare(exprs, c -> c == 0, useInts);
			case "!=" -> ExpressionResult.compare(exprs, c -> c != 0, useInts);

			// Logical
			case "&" -> ExpressionResult.calculateBool(exprs, Boolean::logicalAnd);
			case "|" -> ExpressionResult.calculateBool(exprs, Boolean::logicalOr);
			case "!" -> new ExpressionResult(!exprs.getFirst().bool());

			default -> throw new NotConstexprException("Unknown operator: " + this.operator);
		};
	}
}