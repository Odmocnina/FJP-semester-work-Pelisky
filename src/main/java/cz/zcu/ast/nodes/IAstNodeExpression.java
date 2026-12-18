package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.NotImplemented;
import cz.zcu.symboltable.Symbol;

public interface IAstNodeExpression extends IAstNode {
	/**
	 * Return the type of the value of the expression.
	 * For example, a literal {@code 1} would return {@code INT}.
	 * While an operator call {@code >(1, 2)} would return {@code BOOL}.
	 *
	 * @return The type of the value of the expression.
	 */
	Symbol.VarType getExpressionResultType();

	/**
	 * If this expression can be evaluated at compile-time, return the result of this expression.
	 * Should be the exact same as if the expression was evaluated at runtime.
	 *
	 * @return Result of this expression.
	 * @throws NotConstexprException If the contents of this expression cannot be evaluated at compile time.
	 */
	default ExpressionResult getResult() throws NotConstexprException {
		throw new NotConstexprException("Default for expression nodes " + this.getClass().getCanonicalName());
	}

	@Override
	default IAstNodeExpression optimize() {
		IAstNodeExpression result;
		try {
			ExpressionResult expressionResult = getResult();
			var exprrestype = getExpressionResultType();
			switch (exprrestype) {
				case INT -> {
					result = new IntegerNode(expressionResult.integer());
				}
				default -> {throw new NotImplemented("Non-integer constexpr");
				}
			}
		} catch (NotConstexprException e) {
			return null;
		}
		return result;
	}
}
