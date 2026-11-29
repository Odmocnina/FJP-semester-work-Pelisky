package cz.zcu.symboltable;

/**
 * {@link SymbolTable} entries. Defines a symbol with everything needed to store it and analyze expressions using it.
 *
 * @param level      Level of symbol. (TODO: evaluate if actually necessary)
 * @param identifier Identifier (i.e. name of symbol)
 * @param stype      Type of the symbol's value - {@link  VarType}
 * @param address    Address within the given level (remember to add a 3 when calculating to account for call frame)
 * @param vtype      Type of symbol itself - {@link SymbolType}
 */
public record Symbol(int level, String identifier, SymbolType stype, int address, VarType vtype) {
	/**
	 * Simpler constructor that sets level as 0 and has a more natural order of arguments.
	 * Might become default.
	 *
	 * @param identifier Identifier (i.e. name of symbol)
	 * @param stype      Type of the symbol's value - {@link  VarType}
	 * @param vtype      Type of symbol itself - {@link SymbolType}
	 * @param address    Address within the given level (remember to add a 3 when calculating to account for call frame)
	 */
	public Symbol(String identifier, SymbolType stype, VarType vtype, int address) {
		this(0, identifier, stype, address, vtype);
	}

	/**
	 * Describes the kind of symbols this entry refers to - function, variable etc.
	 */
	public enum SymbolType {
		VARIABLE, FUNCTION
	}

	/**
	 * Type of the expression returned by the symbol.
	 * Type of variables/constants and return vtype of functions
	 */
	public enum VarType {
		VOID, INT, REAL, BOOL
	}
}
