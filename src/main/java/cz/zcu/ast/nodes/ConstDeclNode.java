package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.VariableRedeclarationException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.ArrayType;
import cz.zcu.utils.SemanticHelper;

import java.util.List;

/************************************************************
 * Represents one constant declaration in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ************************************************************/
public class ConstDeclNode implements IAstNode {

    /** type of the constant **/
    public String type;

    /** name of the constant **/
    public String name;

    /** the constant value or expression that gives the value **/
    public IAstNodeExpression expression;

    /**
     * Creates a new node for the constant declaration
     *
     * @param type type of the declared constant
     * @param name name of the declared constant
     * @param expression value or expression giving the value of the constant
     **/
    public ConstDeclNode(String type, String name, IAstNodeExpression expression) {
        this.type = type;
        this.name = name;
        this.expression = expression;
    }

    /**
     * Method that does semantic check on definition
     *
     * @param scope the current scope for analysis
     * @throws Exception if the check finds a problem
     **/
    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        SymbolTable.Scope globalScope = SymbolTable.GLOBAL_SCOPE;

        // check if in the top/global scope isn't already scope/constant named the same
        if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(globalScope, this.name) != null) {
            throw new VariableRedeclarationException(this.name);
        }

        // check if in constant declaration isn't variable
        //int A := 5;              // ✓ literal
        //real PI := 3.14;         // ✓ literal
        //int B := +(A, 1);        // ✓ operator + constant
        //int C := -(B);           // ✓ unary minus with another constant
        //bool D := <(A, 10);      // ✓ comparison of constant and literal
        //
        //int E := x;              // ✗ x is not constant (variable, or it doesn't exist)
        //int F := addNumbers(1, 2); // ✗ cant call a function
        //int G := +(A, x);        // ✗ inside the operator is a variable
        //int H := Z;              // ✗ Z not declared yet
        if (!SemanticHelper.isCompileTimeConstant(expression)) {
            throw new NotConstexprException("Constant '" + this.name
                    + "' must be initialized only by literals, operators and other constants");
        }

        this.expression.analyze(globalScope);

        // store the value in the table of symbols, the negative address is so that it's not saved in stack and it's not
        // necessary to check if something isn't changing it
        var resexpression = this.expression;
        try {
            var tmp = this.expression.optimize(globalScope);
            if (tmp != null) {
                resexpression = tmp;
            }
        } catch (NotConstexprException e) {
            resexpression = this.expression;
        } finally {
            if (this.type.startsWith("array")) {
                var info = ArrayType.ParseType(this.type);
                SymbolTable.SYMBOL_TABLE.putSymbol(globalScope,
                        new Symbol(this.name, Symbol.SymbolType.CONSTANT, info.type(), -1, resexpression));
            } else {
                SymbolTable.SYMBOL_TABLE.putSymbol(globalScope,
                        new Symbol(this.name, Symbol.SymbolType.CONSTANT, Symbol.VarType.valueOf(this.type.toUpperCase()), -1, resexpression));
            }
        }
    }

    /**
     * Code generation method for constant declaration, here we don't have to do anything since
     * values of constants are hold in the symbol table
     *
     * @param scope the current scope for code generation
     * @return List of PL/0 instructions, here nothing
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope scope) {
        return List.of(); // constant definition does nothing by itself
    }
}