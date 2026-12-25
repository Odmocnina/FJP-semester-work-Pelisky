package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.IntInstruction;
import cz.zcu.codegen.instructions.RetInstruction;
import cz.zcu.exceptions.NonScalarException;
import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.exceptions.VariableRedeclarationException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/************************************************************
 * Represents one function declaration in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ************************************************************/
public class FuncDeclNode extends ProcDeclNode {

    /** type that the function is returning **/
    public final String returnType;

    /**
     * Creates a new node for representing the function
     *
     * @param name name of the function
     * @param parameters parameters of the function
     * @param returnType return type of the function
     * @param body code of the function
     **/
    public FuncDeclNode(String name, List<Parameter> parameters, String returnType, BlockNode body) {
        super(name, parameters, body);
        this.returnType = returnType;
        // return is a reserved keyword so we know it can't be used as another parameter name
        this.parameters.addFirst(new Parameter("return", returnType));
    }

    /**
     * Registers the function and its return type in the global scope. Called for all procedures and functions
     * before semantic analysis, so that they can be called before their declaration.
     *
     * @throws VariableRedeclarationException if the name is already defined in the global scope
     * @throws NonScalarException             if the return type is not a scalar type
     **/
    @Override
    public void declare() {
        var global = SymbolTable.GLOBAL_SCOPE;
        if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(global, this.name) != null) {
            throw new VariableRedeclarationException(this.name);
        }
        Symbol.VarType rettype;
        try {
        rettype = Symbol.VarType.valueOf(returnType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new NonScalarException("return values of functions");
        }

        SymbolTable.SYMBOL_TABLE.putSymbol(global,
                new Symbol(this.name, Symbol.SymbolType.FUNCTION, rettype,-1, this));
    }

}