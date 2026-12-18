package cz.zcu.ast;

/**
 * Union type for the possible return values from {@link cz.zcu.ast.nodes.IAstNodeExpression::getResult}
 * Any of the values may be null, so check first.
 * {@link cz.zcu.ast.nodes.IAstNodeExpression::getExpressionResultType} can be used to determine which one will be populated.
 *
 * @param integer Resulting integer
 * @param real    Resulting floating point number
 * @param bool    Result as a boolean
 * @param str     Resulting string
 */
public record ExpressionResult(int integer, double real, boolean bool, String str) {

	/**
	 * Helper constructor for integer results
	 *
	 * @param integer Result of the expression as an integer
	 */
	public ExpressionResult(int integer) {
		this(integer, 0.0F, false, null);
	}

	/**
	 * Helper constructor for floating point results
	 *
	 * @param real Result of the expression as a double
	 */
	public ExpressionResult(double real) {
		this(0, real, false, null);
	}

	/**
	 * Helper constructor for boolean results
	 *
	 * @param bool Result of the expression as a boolean
	 */
	public ExpressionResult(boolean bool) {
		this(0, 0.0F, bool, null);
	}

	/**
	 * Helper constructor for expression that result in a string
	 *
	 * @param str Result of the expression as a string
	 */
	public ExpressionResult(String str) {
		this(0, 0.0F, false, str);
	}
}
