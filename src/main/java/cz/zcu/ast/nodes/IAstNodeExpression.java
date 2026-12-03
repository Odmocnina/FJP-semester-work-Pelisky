package cz.zcu.ast.nodes;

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

	// TODO: add a getResult here for constant expressions
}
