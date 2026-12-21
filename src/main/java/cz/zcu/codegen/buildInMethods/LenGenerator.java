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
	private LenGenerator() {
	}

	public static LitInstruction generateLenOperator(IAstNodeExpression arg, SymbolTable.Scope scope) {
		var res = getLen(arg, scope);
		if (res == -1) {

			return null;
		} else {
			return new LitInstruction(res);
		}
	}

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
