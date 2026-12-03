package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.StoreInstruction;
import cz.zcu.exceptions.UnknownType;
import cz.zcu.exceptions.TakenIdentifier;
import cz.zcu.exceptions.VariableRedeclaration;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a variable declaration node in the abstract syntax tree (AST).
 * This node contains the vtype, name, and optional assignment expression for a variable.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class VarDeclNode implements IAstNode {

    /** vtype of the variable **/
    public String type;

    /** name of the variable **/
    public String name;

    /** assigment of the variable, can be null **/
    public IAstNode expression;

    /** address within the local block */
    public Integer address = null;

    /**
     * Create new node for declaration of new variable
     *
     * @param type vtype of the variable
     * @param name name of the variable
     * @param expression assigment of the variable, can be null
     **/
    public VarDeclNode(String type, String name, IAstNode expression) {
        this.type = type;
        this.name = name;
        this.expression = expression;
    }

    /**
     * Analyzes the variable declaration node by checking its vtype, name, and expression.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        if (this.name == null) {
            throw new Exception("Variable name is null");
        }

        // try to find the symbol to which we want to assign
        Symbol s = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.name);

        // if the var we want to declare exists throw exception
        if (s != null) {
            throw new TakenIdentifier("Already taken identifier '" + this.name + "'");
        }

        // check if the expression is correct
        if (this.expression != null) {
            this.expression.analyze(tableOfCurrentScope);
        }

        if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(tableOfCurrentScope, this.name) != null) {
            throw new VariableRedeclaration(this.name);
        }
        // +3 since the first three spots are always reserved
        try {
            SymbolTable.SYMBOL_TABLE.putSymbol(tableOfCurrentScope, new Symbol(this.name, Symbol.SymbolType.VARIABLE, Symbol.VarType.valueOf(this.type.toUpperCase()), tableOfCurrentScope.getLocalVariableCount()+3));
        } catch (IllegalArgumentException e) {
            throw new UnknownType(this.name, this.type);
        }
    }

    /**
     * Function for generation of the PL/0 assembler instructions
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return list of instructions of the variable declaration
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        if (this.expression == null) {
            return List.of();
        }
        // this is for situation when the node being assigned returns unchangeable list
        var instructs = new ArrayList<>(this.expression.generate(tableOfCurrentScope));
        // variables are always local
        instructs.add(new StoreInstruction(0, SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(tableOfCurrentScope, this.name).address()));
        return instructs;
    }
}
