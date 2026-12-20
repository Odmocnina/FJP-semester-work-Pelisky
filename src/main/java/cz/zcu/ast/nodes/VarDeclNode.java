package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.StoreInstruction;
import cz.zcu.exceptions.*;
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
    public IAstNodeExpression expression;

    /** address within the local block */
    public Integer address = null;

    /**
     * Create new node for declaration of new variable
     *
     * @param type vtype of the variable
     * @param name name of the variable
     * @param expression assigment of the variable, can be null
     **/
    public VarDeclNode(String type, String name, IAstNodeExpression expression) {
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
            throw new TakenIdentifierException("Already taken identifier '" + this.name + "'");
        }

        if (this.expression instanceof CallNode call && call.isRead()) {
            if (this.type.startsWith("array")) {
                throw new InvalidInitializerException("Arrays can only be initialized with array or string literals");
            }
            try {
                call.setReadTargetType(Symbol.VarType.valueOf(this.type.toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new UnknownTypeException(this.name, this.type);
            }
        }

        // check if the expression is correct
        if (this.expression != null) {
            this.expression.analyze(tableOfCurrentScope);
        }

        if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(tableOfCurrentScope, this.name) != null) {
            throw new VariableRedeclarationException(this.name);
        }
        // +3 since the first three spots are always reserved
        try {
            if (this.type.startsWith("array")) {
                var parts = this.type.split("-");
                if (parts.length != 3) {
                    throw new RuntimeException(String.format("Invalid array type '%s', this shouldn't happen", this.type));
                }
                var expsize = Integer.parseInt(parts[2]);
                // find out if the initializer is a string constant and use that for creating the symbol entry instead of the variable
                if (this.expression instanceof IdentificationNode id) {
                    var sym = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, id.name);
                    if (sym != null) {
                        if (sym.stype() == Symbol.SymbolType.CONSTANT && sym.vtype() == Symbol.VarType.STR) {
                            if (sym.value() instanceof IAstNodeArrayLit a) {
                                this.expression = a;
                            } else {
                                throw new RuntimeException("The value of a constant string symbol was not a string (this shouldn't happen)");
                            }
                        } else {
                            throw new InvalidInitializerException("Arrays can only be initialized with array or string literals");
                        }
                    } else {
                        throw new UnknownSymbolException(id.name);
                    }
                }
                // check if initializer is actually valid and create symbol
                if (this.expression instanceof IAstNodeArrayLit arr) {
                    if ((arr.getSize() != 0) && (arr.getSize() != expsize)) {
                        throw new IncorrectNumberOfArugumentsException(this.name);
                    }
                    var exptype = Symbol.VarType.valueOf(parts[1].toUpperCase());
                    if (exptype != arr.getExpressionResultType()) {
                        throw new TypeMismatchException(exptype.name(), arr.getExpressionResultType().name());
                    }
                    SymbolTable.SYMBOL_TABLE.putSymbol(tableOfCurrentScope,
                            new Symbol(this.name, Symbol.SymbolType.ARRAY, Symbol.VarType.valueOf(parts[1].toUpperCase()),
                                    tableOfCurrentScope.getLocalVariableCount()
                                            + SymbolTable.FIRST_VARIABLE_ADDRESS,
                                    new IntegerNode(expsize)));
                } else {
                    throw new InvalidInitializerException("Arrays can only be initialized with array or string literals");
                }
            } else if (this.type.startsWith("str")) {
                throw new StringVariableException();
            } else {
                Symbol.VarType declared = Symbol.VarType.valueOf(this.type.toUpperCase());
                // the initial value has to have the same type as the variable
                if (this.expression != null && this.expression.getExpressionResultType() != declared) {
                    throw new TypeMismatchException(declared.name(), this.expression.getExpressionResultType().name());
                }
                SymbolTable.SYMBOL_TABLE.putSymbol(tableOfCurrentScope, new Symbol(this.name,
                        Symbol.SymbolType.VARIABLE, Symbol.VarType.valueOf(this.type.toUpperCase()),
                        tableOfCurrentScope.getLocalVariableCount() + SymbolTable.FIRST_VARIABLE_ADDRESS));
            }
        } catch (IllegalArgumentException e) {
            throw new UnknownTypeException(this.name, this.type);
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

        if (this.type.startsWith("array")) {
            if (this.expression instanceof IAstNodeArrayLit arr) {
                if (arr.getSize() != 0) {
                    // go from the back to preserve the order
                    var mysym = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(tableOfCurrentScope, this.name);
                    for (int i = arr.getSize()-1; i >= 0; i--) {
                        instructs.add(new StoreInstruction(0, mysym.address() + i));
                    }
                } else {
                    return instructs;
                }
            } else {
                // redundant with the analysis above, but makes javac happier and we need to cast anyway
                throw new InvalidInitializerException("Arrays can only be initialized with array literals");
            }
        } else {
            // variables are always local
            instructs.add(new StoreInstruction(0, SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(tableOfCurrentScope, this.name).address()));
        }
        return instructs;

    }
}
