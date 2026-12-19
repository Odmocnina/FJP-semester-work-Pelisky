package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.IncorrectOperatorException;
import cz.zcu.exceptions.NotImplemented;
import cz.zcu.exceptions.TypeMismatch;
import cz.zcu.exceptions.UnknownSymbol;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.SemanticHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an array variable being dereferenced in code via the square bracket operator.
 * Hopefully could be reused in the future for strings as well.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 **/
public class ArrayUseNode implements IAstNodeExpression {
	/**
	 * Expression used to index into the array
	 */
	public IAstNodeExpression offset;

	/**
	 * Name of the array being referenced
	 */
	public String name;

	/**
	 * So we can satisfy {@link getExpressionResultType} without needing to add the scope
	 */
	private Symbol.VarType type = null;

	public ArrayUseNode(String name, IAstNodeExpression offset) {
		this.offset = offset;
		this.name = name;
	}

	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		offset.analyze(tableOfCurrentScope);
		if (this.offset.getExpressionResultType() != Symbol.VarType.INT) {
			throw new TypeMismatch(Symbol.VarType.INT.name(), this.offset.getExpressionResultType().name());
		}
		Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);
		if (s == null) {
			throw new UnknownSymbol(this.name);
		}
		if (s.stype() != Symbol.SymbolType.ARRAY && s.vtype() != Symbol.VarType.STR) {
			throw new IncorrectOperatorException("Array subscripts can only be used for array variables (for now)");
		}
		this.type = s.vtype();
		// TODO: check bounds if possible
	}

	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);
		if (s.stype() != Symbol.SymbolType.ARRAY && s.vtype() != Symbol.VarType.STR) {
			throw new IncorrectOperatorException("Array subscripts can only be used for array variables (for now)");
		}
		if (this.offset instanceof IntegerNode i) {
			if (s.stype() == Symbol.SymbolType.ARRAY) {
				return List.of(new LodInstruction(s.address() + i.value));
			} else { // string
				if (s.value() instanceof StringNode string) {
					var retchar = (IntegerNode) string.getElements().get(i.value);
					return List.of(new LitInstruction(retchar.value));
				} else {
					throw new RuntimeException("The value of a string constants was not a StringNode (this shouldn't happen)");
				}
			}
		} else {
			var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
			if (s.stype() == Symbol.SymbolType.ARRAY) {
				instr.add(new LitInstruction(0)); // level for DLOD
				instr.add(new LitInstruction(s.address()));
				instr.addAll(this.offset.generate(tableOfCurrentScope));
				instr.add(new OperationInstruction(OperationPar.OPS.ADD)); // final address for DLOD
				instr.add(new DLodInstruction());
				return instr;
			} else { // string
				if (!SemanticHelper.isCompileTimeConstant(offset)) {
					throw new NotImplemented("String dereferences with non-compile-time-constants (copy the string to an array)");
				} else {
					int realoff = offset.getResult().integer();
					return ((StringNode) s.value()).getElements().get(realoff).generate(tableOfCurrentScope);
				}
			}
		}
	}

	@Override
	public Symbol.VarType getExpressionResultType() {
		if (this.type == null) {
			throw new RuntimeException("Arrau subscript was required to return type before it was analyzed");
		} else if (this.type == Symbol.VarType.STR) {
			return Symbol.VarType.INT; // dereferencing a string gets an int
		} else {
			return this.type;
		}
	}

}
