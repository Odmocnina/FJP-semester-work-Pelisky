package cz.zcu.codegen.buildInMethods;

import cz.zcu.ast.nodes.*;
import cz.zcu.codegen.instructions.LitInstruction;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/******************************************
 * Class for generating code for the len() built-in function.
 * Behaves the same as in Python.
 * Returns the length of whatever array/string variable/constant it was given as an int.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public final class LenGenerator {

	/**
	 *  Private constructor, the class only contains static methods and should not be instantiated
	 **/
	private LenGenerator() {
	}

	/**
	 * Generates an instruction that loads the length of the given argument.
	 * The length is determined at compile time.
	 *
	 * @param arg   argument of the len() function
	 * @param scope scope in which to start looking for the symbol if the argument is an identifier
	 * @return instruction with the length as a literal, or {@code null} if the length cannot be determined
	 **/
	public static LitInstruction generateLenOperator(IAstNodeExpression arg, SymbolTable.Scope scope) {
		var res = getLen(arg, scope);
		if (res == -1) {

			return null;
		} else {
			return new LitInstruction(res);
		}
	}

	/**
	 * Determines the length of the given array or string at compile time.
	 *
	 * @param arg   array literal or identifier whose length is requested
	 * @param scope scope in which to start looking for the symbol if the argument is an identifier
	 * @return length of the argument, or {@code -1} if it cannot be determined
	 **/
	public static int getLen(IAstNodeExpression arg, SymbolTable.Scope scope) {
		int res = -1;
		if (arg instanceof IAstNodeArrayLit l) {
			return l.getSize();
		} else if (arg instanceof IdentificationNode n) {
			var s = SymbolTable.SYMBOL_TABLE.getSymbol(scope, n.name);
			if (s.vtype() == Symbol.VarType.STR) {
				res = ((StringNode) s.value()).value.length();
			} else if (s.stype() == Symbol.SymbolType.ARRAY) {
				res = ((IntegerNode) s.value()).value;
			} else if (s.stype() == Symbol.SymbolType.CONSTANT) {
				res = ((IAstNodeArrayLit) s.value()).getSize();
			}
			return res;
		}
		return res;
	}
}
