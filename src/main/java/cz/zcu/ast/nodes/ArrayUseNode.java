package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.*;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.SemanticHelper;

import java.util.ArrayList;
import java.util.List;

/************************************************************************
 * Represents an array variable being dereferenced in code via the square bracket operator.
 * Hopefully could be reused in the future for strings as well.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ************************************************************************/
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

	/**
	 * Creates a new node for accessing an element of an array.
	 *
	 * @param name   name of the array being referenced
	 * @param offset expression used to index into the array
	 **/
	public ArrayUseNode(String name, IAstNodeExpression offset) {
		this.offset = offset;
		this.name = name;
	}

	/**
	 * Checks that the index is an integer and that the symbol exists and can be indexed.
	 * The bounds of the array are not checked.
	 *
	 * @param tableOfCurrentScope the current scope for analysis
	 * @throws TypeMismatchException      if the index is not an integer
	 * @throws UnknownSymbolException     if no symbol with the given name exists
	 * @throws IncorrectOperatorException if the symbol is not an array, string or constant array
	 * @throws Exception                  if the analysis of the index fails
	 **/
	@Override
	public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
		offset.analyze(tableOfCurrentScope);
		if (this.offset.getExpressionResultType() != Symbol.VarType.INT) {
			throw new TypeMismatchException(Symbol.VarType.INT.name(), this.offset.getExpressionResultType().name());
		}
		Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);
		if (s == null) {
			throw new UnknownSymbolException(this.name);
		}
		if (s.stype() != Symbol.SymbolType.ARRAY && s.vtype() != Symbol.VarType.STR && !(s.stype() == Symbol.SymbolType.CONSTANT && s.value() instanceof IAstNodeArrayLit)) {
			throw new IncorrectOperatorException("Array subscripts can only be used for array variables (for now)");
		}
		this.type = s.vtype();
		// TODO: check bounds if possible
	}

	/**
	 * Generates code that loads the selected element onto the stack.
	 * Array variables can be indexed by any expression, strings only by a compile-time constant.
	 *
	 * @param tableOfCurrentScope the current scope for code generation
	 * @return list of instructions that load the element
	 * @throws NotImplementedException if a string is indexed by a value known only at runtime
	 **/
	@Override
	public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
		Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);
		if (this.offset instanceof IntegerNode i) {
			// constant offsets shortcuts
			// TODO: replace with just optimizing
			if (s.stype() == Symbol.SymbolType.ARRAY) {
				return List.of(new LodInstruction(s.address() + i.value));
			} else if (s.vtype() == Symbol.VarType.STR) { // string
				if (s.value() instanceof StringNode string) {
					var retchar = (IntegerNode) string.getElements().get(i.value);
					return List.of(new LitInstruction(retchar.value));
				} else {
					throw new RuntimeException("The value of a string constants was not a StringNode (this shouldn't happen)");
				}
			} else {
				return ((IAstNodeArrayLit) s.value()).getElements().get(i.value).generate(tableOfCurrentScope);
			}
		} else {
			// offset is only known at runtime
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
					throw new NotImplementedException("String dereferences with non-compile-time-constants (copy the string to an array)");
				} else {
					int realoff = offset.getResult(tableOfCurrentScope).integer();
					return ((StringNode) s.value()).getElements().get(realoff).generate(tableOfCurrentScope);
				}
			}
		}
	}

	/**
	 * Gets the type of the result expression
	 *
	 * @return type of the result of the expression
	 **/
	@Override
	public Symbol.VarType getExpressionResultType() {
		if (this.type == null) {
			throw new RuntimeException("Array subscript was required to return type before it was analyzed");
		} else if (this.type == Symbol.VarType.STR) {
			return Symbol.VarType.INT; // dereferencing a string gets an int
		} else {
			return this.type;
		}
	}

	/**
	 * Returns the result of the expression
	 *
	 * @param scope scope where the expression is done
	 * @return the result of the expression
	 * @throws NotConstexprException when the array operation was not used for a constant length
	 **/
	@Override
	public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
		Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(SymbolTable.GLOBAL_SCOPE, this.name);
		if (s == null || s.stype() != Symbol.SymbolType.CONSTANT) {
			throw new NotConstexprException("Array subscript was not used on a constant");
		}
		var offset = this.offset.getResult(scope).integer();
		if (s.value() instanceof IAstNodeArrayLit l) {
			return l.getElements().get(offset).getResult(scope);
	 	} else {
			throw new RuntimeException("Contents of symbol were not an array literal node when generating constexpr");
		}
	}
}
