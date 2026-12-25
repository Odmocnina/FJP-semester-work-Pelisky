package cz.zcu.symboltable;

import cz.zcu.ast.nodes.IntegerNode;
import cz.zcu.ast.nodes.BlockNode;

import java.util.*;

/*******************************************************
 * Class representing symbol table. It holds the state of current state of nesting with its subclass
 * {@link Scope}
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 *******************************************************/
public class SymbolTable {
	// We need to know which function or block we are currently in - this is what Scope encapsulates
	// and only then can we unambiguously identify which symbol we want
	// TODO: maybe we could drop this top-level map and move the maps directly into the Scope class?
	private final Map<Scope, Map<String, Symbol>> symbolTable = new HashMap<>();

	/** address of the first local variable in a stack frame: 3 slots of the frame header (SB, DB, PC), then the
	 *  temporary slots of the built-in functions (read, writeln), only after them the variables **/
	public static final int FIRST_VARIABLE_ADDRESS = 3 + BlockNode.BUILTIN_TEMP_VARS_COUNT;

	/** beginning scope, its global **/
	private Scope currentScope = GLOBAL_SCOPE;

	/**
	 * Constructor of the symbol table, creates the HashMap, and sets current scope to global scope
	 **/
	private SymbolTable() {
		this.symbolTable.put(GLOBAL_SCOPE, new HashMap<>());
	}


	/** Global scope, here goes all constants, function, procedures **/
	public static final Scope GLOBAL_SCOPE = new Scope(null, "Global");

	// TODO: specific scopes for functions, procedures and constants, so they can be recovered from anywhere
	// (Global scope doesn't actually contain anything, it just has child scopes - maybe we should rewrite it a bit)

	/** Public instance of the singleton, symbol table needs to be seen in whole project so it singleton **/
	public static final SymbolTable SYMBOL_TABLE = new SymbolTable();

	/**
	 * toString method returning string representation of the Symbol Table
	 *
	 * @return string representation of the symbol table
	 **/
	@Override
	public String toString() {
		return "SymbolTable{" +
				"symbolTable=" + symbolTable +
				'}';
	}

	/**
	 * Enters an inner scope/block. This version is for named scopes, i.e. functions and procedures.
	 * Updates the current scope of the symbol table.
	 *
	 * @param ID any unique ID, ideally the name of the function
	 * @return the newly created {@link Scope} for later navigation in the table
	 **/
	public Scope pushScope(String ID) {
		var res = this.pushScope(this.currentScope, ID);
		this.currentScope = res;
		return res;
	}

	/**
	 * Enters an inner scope/block. This version is for named scopes, i.e. functions and procedures.
	 * Does NOT update the current scope of the symbol table.
	 *
	 * @param scope the {@link Scope} to which the new nested {@link Scope} is added
	 * @param ID    any unique ID, ideally the name of the function
	 * @return the newly created {@link Scope} for later navigation in the table
	 **/
	public Scope pushScope(Scope scope, String ID) {
		var newscope = new Scope(scope, ID);
		scope.children.add(newscope);
		this.symbolTable.put(newscope, new HashMap<>());
		return newscope;
	}

	/**
	 * Shorthand version of {@code pushScope} for anonymous scopes such as blocks.
	 * Updates the currently tracked scope.
	 *
	 * @return the newly created {@link Scope} for later navigation in the table
	 **/
	public Scope pushScope() {
		return this.pushScope("AnonBlock");
	}

	/**
	 * Shorthand version of {@code pushScope} for anonymous scopes such as blocks, but with an explicitly given scope.
	 * Does NOT update the tracked scope.
	 *
	 * @return the newly created {@link Scope} for later navigation in the table
	 **/
	public Scope pushScope(Scope scope) {
		return this.pushScope(scope, "AnonBlock");
	}

	/**
	 * Moves one level up, to the parent scope.
	 * Only needs to be called when using the methods that keep track of the current scope for us.
	 * In that case, it must be called every time a block is exited!
	 * It is safe to call even when already in the top-level scope.
	 *
	 * @return the scope the table is in after the move
	 **/
	public Scope popScope() {
		if (this.currentScope == GLOBAL_SCOPE) {
			return GLOBAL_SCOPE;
		}
		this.currentScope = this.currentScope.parent;
		return currentScope;
	}

	/**
	 * Returns the {@link Symbol} from the given scope, or from one of its parent scopes if it is not found there.
	 *
	 * @param scope scope in which the search starts and whose parent scopes are also searched
	 * @param ID    identifier of the requested symbol
	 * @return the found symbol, or {@code null} if it does not exist
	 **/
	public Symbol getSymbol(Scope scope, String ID) {
		var tmpscope = scope;
		var scopesymbols = symbolTable.get(tmpscope);

		Symbol result = scopesymbols.get(ID);
		while (result == null) {
			// nic jsme nenasli
			if (tmpscope == GLOBAL_SCOPE) {
				break;
			} else {
				tmpscope = tmpscope.parent;
				scopesymbols = symbolTable.get(tmpscope);
				result = scopesymbols.get(ID);
			}
		}
		return result;
	}

	/**
	 * Returns the {@link Symbol} from the current scope, or from a parent scope if it is not found there.
	 *
	 * @param ID identifier of the requested symbol
	 * @return the found symbol, or {@code null} if it does not exist
	 **/
	public Symbol getSymbol(String ID) {
		return this.getSymbol(this.currentScope, ID);
	}

	/**
	 * Ekvivalent funkce {@code getSymbol}, akorat nehleda v rodicovskych {@code Scope}. Bude neco najde rovnou, nebo nic.
	 *
	 * @param scope Scope ve kterem hledat
	 * @param ID    ID symbolu, ktery hledame
	 * @return Bud nalezeny symbol, nebo {@code null}
	 */
	public Symbol getSymbolLocalOnly(Scope scope, String ID) {
		return this.symbolTable.get(scope).get(ID);
	}

	/**
	 * Ekvivalent funkce {@code getSymbol}, akorat nehleda v rodicovskych {@code Scope}. Bude neco najde rovnou, nebo nic.
	 * Zacina od momentalniho scope.
	 *
	 * @param ID ID symbolu, ktery hledame
	 * @return Bud nalezeny symbol, nebo {@code null}
	 */
	public Symbol getSymbolLocalOnly(String ID) {
		return this.getSymbolLocalOnly(this.currentScope, ID);
	}

	/**
	 * Vlozi do tabulky symbolu symbol do daneho Scope
	 *
	 * @param scope  Scope do ktereho symbol vlozit
	 * @param symbol Symbol ktery vlozit
	 */
	public void putSymbol(Scope scope, Symbol symbol) {
		this.symbolTable.get(scope).put(symbol.identifier(), symbol);
	}

	/**
	 * Shorthand for creating local variables instead of the bulky {@code putSymbol}
	 *
	 * @param scope Scope to put the variable in
	 * @param name  Name of the variable
	 * @param type  Type of the variable
	 * @return Symbol referencing the local variable
	 */
	public Symbol putLocalVariable(Scope scope, String name, Symbol.VarType type) {
		// +3 because of reserved pointers
	//	var res = new Symbol(name, Symbol.SymbolType.VARIABLE, type,scope.getLocalVariableCount() + 3);
		var res = new Symbol(name, Symbol.SymbolType.VARIABLE, type,
				scope.getLocalVariableCount() + FIRST_VARIABLE_ADDRESS);
		this.symbolTable.get(scope).put(name, res);
		return res;
	}

	/**
	 * Creates an anonymous variable which is guaranteed to be unused in the scope.
	 * Useful for things like loops. Defaults to using an int.
	 *
	 * @param scope Scope to create the variable in
	 * @return The symbol referencing the anonymous variable
	 */
	public Symbol putAnonymousVariable(Scope scope) {
		var anonname = "Anonvar";
		var r = new Random();
		while (this.symbolTable.get(scope).containsKey(anonname)) {
			anonname = "Anonvar " + r.nextInt();
		}
		return this.putLocalVariable(scope, anonname, Symbol.VarType.INT);
	}

	/**
	 * Inserts a symbol into the current scope of the symbol table.
	 *
	 * @param symbol the symbol to insert
	 **/
	public void putSymbol(Symbol symbol) {
		this.putSymbol(this.currentScope, symbol);
	}

	/**
	 * Method for putting a parameter of method into the symbol table. Used for procedures and functions. Parameters
	 * are over the header of the procedure, so they are stored in negative addresses.
	 *
	 * @param scope   Scope to put the parameter in
	 * @param name    Name of the parameter
	 * @param type    Type of the parameter
	 * @param address Address of the parameter
	 * @return Symbol referencing the parameter
	 */
	public Symbol putParameter(Scope scope, String name, Symbol.VarType type, int address) {
		var res = new Symbol(name, Symbol.SymbolType.VARIABLE, type, address);
		this.symbolTable.get(scope).put(name, res);
		return res;
	}


	/**
	 * Simple class for defining a scope. Serves as the first key for the symbol table {@link SymbolTable}.
	 * There should be no need to deal with it outside the needs of the {@link SymbolTable} class.
	 * Instances intentionally cannot be created externally, so that they can be relied on to always be recorded in the
	 * symbol table.
	 */
	public static class Scope {

		/** name of the function or procedure this scope belongs to, or another unique ID of the scope **/
		private final String funcname;

		/** parent scope, {@code null} for the top-level scope **/
		private final Scope parent;

		/** scopes nested directly in this scope **/
		private final List<Scope> children = new LinkedList<>();

		/**
		 * Creates a new scope. Does not add it to the children of the parent scope.
		 *
		 * @param parent   parent scope, or {@code null} if this is the top-level scope
		 * @param funcname name of the function or another unique ID of the scope
		 **/
		protected Scope(Scope parent, String funcname) {
			this.parent = parent;
			this.funcname = funcname;
		}

		/**
		 * Returns the name of this scope.
		 *
		 * @return name of the function or another unique ID of the scope
		 **/
		public String getFuncname() {
			return funcname;
		}

		/**
		 * Returns the parent scope.
		 *
		 * @return the parent scope, or {@code null} if this is the top-level scope
		 **/
		public Scope getParent() {
			return parent;
		}

		/**
		 * Finds a direct child scope by its name. Does not search deeper nested scopes.
		 *
		 * @param name name of the requested scope
		 * @return the found scope, or {@code null} if it does not exist
		 **/
		public Scope getChild(String name) {
			return children.stream().filter(s -> s.funcname.equals(name)).findFirst().orElse(null);
		}

		/**
		 * Returns the text form of this scope, including its parent's name and all nested scopes.
		 *
		 * @return text form of the scope
		 **/
		@Override
		public String toString() {
			return "Scope{" +
					"funcname='" + funcname + '\'' +
					", parent=" + ((parent == null) ? GLOBAL_SCOPE.funcname : parent.funcname) +
					", children=" + children +
					'}';
		}

		/**
		 * Gets the number of variables in current scope
		 *
		 * @return number of variables in current scope
		 **/
		public int getLocalVariableCount() {
			int count = 0;
			Scope current = this;
			while (current != null && current != GLOBAL_SCOPE) {
				var symbols = SYMBOL_TABLE.symbolTable.get(current);
				if (symbols != null) {
					for (Symbol s : symbols.values()) {
						// check if the type of symbol is variable and if from the view of the current scope it isn't on
						// negative address (if it is on negative address it's a parameter of method so it's not counted
						// as a local variable, so we don't count it (var is supposed to be stored on the stack on
						// address 3 but the method would count the params -> it would be stored on the stack on address
						// 3 + number_of_params)
						if (s.stype() == Symbol.SymbolType.VARIABLE  && s.address() >= 0) {
							count++;
						} else if (s.stype() == Symbol.SymbolType.ARRAY) {
							if (s.value() instanceof IntegerNode i) {
								count += i.value;
							} else {
								throw new RuntimeException("Value of array symbol was not a literal size");
							}
						}
					}
				}
				current = current.getParent();
				// TODO: break when scope is a function boundary
			}
			return count;
		}
	}
}
