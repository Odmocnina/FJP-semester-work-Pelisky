package cz.zcu.ast.nodes;

import java.util.List;

/********************************************
 * Interface for nodes that contain multiple sequential values, for example array and string literals.
 * They can be used to initialize arrays.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public interface IAstNodeArrayLit extends IAstNodeExpression {

	/**
	 * Returns true if the literal has 0 elements
	 *
	 * @return true if the literal has 0 elements
	 **/
	default boolean isEmpty() {
		return getSize() == 0;
	}

	/**
	 * Returns the number of elements the literal has.
	 * (So elements for arrays and characters for string literals)
	 * Prefer using this to get the size instead of checking the size of {@link getElements}
	 * since that function may have to do preprocessing and/or extra allocations.
	 *
	 * @return Number of elements in the literal
	 **/
	int getSize();


	/**
	 * Returns a *READ ONLY* list of elements making up the array/string/... literal.
	 *
	 * @return A read-only list of elements in the literal
	 **/
	List<IAstNodeExpression> getElements();

}
