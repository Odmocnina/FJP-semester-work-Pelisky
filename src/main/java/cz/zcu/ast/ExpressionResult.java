package cz.zcu.ast;

import java.util.List;
import java.util.function.*;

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

	/**
	 * Used to perform a mathematical operation en-masse on a list of expression results.
	 *
	 * @param exprs   List of expressions to evaluate. Must all have the same number type set!
	 * @param intOp   Operation if using integers (for example, {@link Integer::sum})
	 * @param realOp  Operation if using doubles (for example, {@link Double::sum}
	 * @param useInts Whether to use the integer fields or real fields and which operator to actually use
	 * @return An ExpressionResult containing the results. Either integer or real will be set depending on {@code useInts}
	 */
	public static ExpressionResult calculateNumeric(List<ExpressionResult> exprs, IntBinaryOperator intOp, DoubleBinaryOperator realOp, boolean useInts) {
		return useInts ? calculate(exprs, intOp) : calculateReal(exprs, realOp);
	}

	/* See above, implementation for integers */
	private static ExpressionResult calculate(List<ExpressionResult> exprs, IntBinaryOperator op) {
		var iterator = exprs.iterator();
		var first = iterator.next();
		int result = first.integer();

		while (iterator.hasNext()) {
			result = op.applyAsInt(result, iterator.next().integer());
		}
		return new ExpressionResult(result);
	}

	/* See above, implementation for real numbers */
	private static ExpressionResult calculateReal(List<ExpressionResult> exprs, DoubleBinaryOperator op) {
		var iterator = exprs.iterator();
		var first = iterator.next();
		double result = first.real();

		while (iterator.hasNext()) {
			result = op.applyAsDouble(result, iterator.next().real());
		}
		return new ExpressionResult(result);
	}

	/**
	 * Used to perform a boolean operation en-masse on a list of expression results.
	 *
	 * @param exprs List of expression results. All must have the boolean field set!
	 * @param op    Operator to use. Lambdas are useful here.
	 * @return Expression result with the boolean field set to the result.
	 */
	public static ExpressionResult calculateBool(List<ExpressionResult> exprs, BinaryOperator<Boolean> op) {
		var iterator = exprs.iterator();
		var first = iterator.next();

		boolean result = first.bool();

		while (iterator.hasNext()) {
			result = op.apply(result, iterator.next().bool());
		}
		return new ExpressionResult(result);
	}

	/**
	 * Compares the values of two Expression results using the given predicate.
	 * Uses either the integer field or the real field.
	 *
	 * @param exprs   List of expression results. Must be exactly of size 2. Both must have the same fields in use.
	 * @param op      Operator to use for comparison. Lambdas are useful here.
	 * @param useInts Whether to use the integer fields or the real fields for comparisons.
	 * @return Result of the comparison as an Expression result. Keep in mind the bool fields will be set here!
	 */
	public static ExpressionResult compare(List<ExpressionResult> exprs, IntPredicate op, boolean useInts) {
		var a = exprs.get(0);
		var b = exprs.get(1);
		int result = useInts ? Integer.compare(a.integer(), b.integer()) : Double.compare(a.real(), b.real());
		return new ExpressionResult(op.test(result));
	}

}
