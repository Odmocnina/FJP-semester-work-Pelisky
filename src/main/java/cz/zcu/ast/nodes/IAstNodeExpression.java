package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

/********************************************
 * Represents an expression in the abstract syntax tree (AST), i.e. a node that has a value and its type.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public interface IAstNodeExpression extends IAstNode {

	/**
	 * Return the type of the value of the expression.
	 * For example, a literal {@code 1} would return {@code INT}.
	 * While an operator call {@code >(1, 2)} would return {@code BOOL}.
	 *
	 * @return The type of the value of the expression.
	 **/
	Symbol.VarType getExpressionResultType();

	/**
	 * If this expression can be evaluated at compile-time, return the result of this expression.
	 * Should be the exact same as if the expression was evaluated at runtime.
	 *
	 * @return Result of this expression.
	 * @throws NotConstexprException If the contents of this expression cannot be evaluated at compile time.
	 **/
	default ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		throw new NotConstexprException("Default for expression nodes " + this.getClass().getCanonicalName());
	}

	/**
	 * Tries to evaluate the expression at compile time and replace it with a literal (constant folding).
	 * This node itself is not modified.
	 *
	 * @param scope Scope in which the expression is evaluated.
	 * @return New literal node with the result, or {@code null} if the expression cannot be evaluated
	 *         at compile time or its type is {@code VOID}.
	 **/
	@Override
	default IAstNodeExpression optimize(SymbolTable.Scope scope) {
		IAstNodeExpression result;
		try {
			ExpressionResult expressionResult = getResult(scope);
			var exprrestype = getExpressionResultType();
			result = switch (exprrestype) {
				case VOID -> null;
				case INT -> new IntegerNode(expressionResult.integer());
				case REAL -> new RealNode(expressionResult.real());
				case BOOL -> new BooleanNode(expressionResult.bool());
				case STR -> new StringNode(expressionResult.str());
			};
		} catch (NotConstexprException e) {
			return null;
		}
		return result;
	}
}
