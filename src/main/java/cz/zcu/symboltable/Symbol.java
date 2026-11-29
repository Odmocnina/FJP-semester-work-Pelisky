package cz.zcu.symboltable;

import cz.zcu.ast.nodes.IAstNode;

/*************************************************************
 * Class representing the entry in the symbol table. {@link SymbolTable}
 *
 * @param level level where is the symbol declared
 * @param identifier name of the symbol (its name in code)
 * @param type type of what the symbol represents
 * @param address address of where the symbol has its things (if variable then value, if func/proc then address to
 *                its code
 * @param value instance of IAstNode with the value, used for constants, so that we don't have to save constants to
 *              addresses
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 **************************************************************/
public record Symbol(int level, String identifier, SymbolType type, int address, IAstNode value) {

	/**
	 * Shorted constructor for variables, function and procedures, constants need to put values, so they use the normal
	 * constructor, everyone else uses this
	 *
	 * @param level level where is the symbol declared
	 * @param identifier name of the symbol (its name in code)
	 * @param type type of what the symbol represents
	 * @param address address of where the symbol has its things (if variable then value, if func/proc then address to
	 *                its code
	 **/
	public Symbol(int level, String identifier, SymbolType type, int address) {
		this(level, identifier, type, address, null);
	}

	/***********************************************
	 * Enum of what the symbols can be (variables, functions, procedures, constants)
	 ***********************************************/
	public enum SymbolType {
		VARIABLE, FUNCTION, PROCEDURES, CONSTANT
	}
}
