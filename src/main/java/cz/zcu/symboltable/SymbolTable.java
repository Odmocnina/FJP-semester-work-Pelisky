package cz.zcu.symboltable;

import cz.zcu.ast.nodes.IntegerNode;
import cz.zcu.ast.nodes.BlockNode;

import java.util.*;

/*******************************************************
 * Class representing symbol table. It holds the state of current state of nesting with its subclass
 * {@link Scope}
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 *******************************************************/
public class SymbolTable {
	// Potrebujeme vedet, v jake funkci, pripadne v jakem bloku, se nachazime - to zaobaluje Scope
	// a pak teprve muzeme jednoznacne identifikovat, ktery symbol chceme
	// TODO: mozna bychom se mohli vykaslat na tuhle toplevel mapu a rovnou presunout mapy dovnitr tridy Scope?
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
	 * Zanoreni do vnitrniho scope/bloku. Tohle je verze pro pojmenovane scope, tzn. funkce a procedury.
	 * Aktualizuje momentalni scope symbol table.
	 *
	 * @param ID Libovolne unikatni ID, idealne tedy nazev funkce
	 * @return Nove vytvoreny {@link Scope} pro pozdejsi navigaci v tabulce.
	 */
	public Scope pushScope(String ID) {
		var res = this.pushScope(this.currentScope, ID);
		this.currentScope = res;
		return res;
	}

	/**
	 * Zanoreni do vnitrniho scope/bloku. Tohle je verze pro pojmenovane scope, tzn. funkce a procedury.
	 * NEaktualizuje momentalni scope symbol table.
	 *
	 * @param scope Do ktereho {@link Scope} pridat novy zanoreny {@link Scope}
	 * @param ID    Libovolne unikatni ID, idealne tedy nazev funkce
	 * @return Nove vytvoreny {@link Scope} pro pozdejsi navigaci v tabulce.
	 */
	public Scope pushScope(Scope scope, String ID) {
		var newscope = new Scope(scope, ID);
		scope.children.add(newscope);
		this.symbolTable.put(newscope, new HashMap<>());
		return newscope;
	}

	/**
	 * Shorthand erze {@code pushScope} pro anonymni scope jako jsou bloky
	 * Aktualizuje momentalne sledovany Scope.
	 *
	 * @return Nove vytvoreny {@link Scope} pro pozdejsi navigaci v tabulce.
	 */
	public Scope pushScope() {
		return this.pushScope("AnonBlock");
	}

	/**
	 * Shorthand erze {@code pushScope} pro anonymni scope jako jsou bloky, akorat s explicitnim blokem
	 * NEaktualizuje sledovany scope,
	 *
	 * @return Nove vytvoreny {@link Scope} pro pozdejsi navigaci v tabulce.
	 */
	public Scope pushScope(Scope scope) {
		return this.pushScope(scope, "AnonBlock");
	}

	/**
	 * Vyskoci o uroven vys.
	 * Je treba volat pouze pokud pouzivame funkce, ktere sleduji momentalni scope za nas.
	 * Pokud pouzivame, zavolat vzdy kdyz vyskocime z bloku!
	 * Je OK volat i pokud uz jsme v nejvyssim scope.
	 *
	 * @return Vrati scope, ve kterem se tabulka nove nachazi.
	 */
	public Scope popScope() {
		if (this.currentScope == GLOBAL_SCOPE) {
			return GLOBAL_SCOPE;
		}
		this.currentScope = this.currentScope.parent;
		return currentScope;
	}

	/**
	 * Vrati {@link Symbol} z daneho scope. pripadne z rodicovskeho scope.
	 *
	 * @param scope Scope ve kterem zacit hledat a jehoz rodicovske scope budou take prohledavany
	 * @param ID    Identifikator symbolu, ktery hledame
	 * @return Bud nalezeny symbol, anebo {@code null}
	 */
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
	 *
	 * Vrati {@link Symbol} z momentalniho scope. pripadne z rodicovskeho scope.
	 *
	 * @param ID Identifikator chteneho symbolu
	 * @return Bud nalezeny symbol, nebo {@code null}
	 */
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
	 * Vlozi do tabulky symbolu symbol do momentalniho Scope
	 *
	 * @param symbol Symbol ktery vlozit
	 */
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
	 * Jednoducha trida pro vymezeni nejakeho scope. Slouzi jako prvni klic pro tabulku symbolu {@link SymbolTable}.
	 * Nemelo by byt treba se ji zabyvat mimo potreby tridy {@link SymbolTable}.
	 * Zamerne je nelze vytvaret externe, abych mohl pocitat s tim, ze vzdy budou zaznamenany v tabulce symbolu.
	 */
	public static class Scope {
		private final String funcname;
		private final Scope parent;
		private final List<Scope> children = new LinkedList<>();

		protected Scope(Scope parent, String funcname) {
			this.parent = parent;
			this.funcname = funcname;
		}

		public String getFuncname() {
			return funcname;
		}

		public Scope getParent() {
			return parent;
		}

		public Scope getChild(String name) {
			return children.stream().filter(s -> s.funcname.equals(name)).findFirst().orElse(null);
		}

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
						// check if the type of symbl is variable and if from the view of the current scope it isnt on
						// negative address (if it is on negative adress its a parameter of method so its not counted as
						// a local variable, so we dont cout it (var is supoosed to be stored on the stack on adress 3
						// but the metohd voud count the params -> it would be stored on the stack on adress 3 +
						// number_of_params)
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
