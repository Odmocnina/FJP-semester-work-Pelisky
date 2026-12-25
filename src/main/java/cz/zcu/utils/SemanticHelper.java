package cz.zcu.utils;

import cz.zcu.ast.nodes.*;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

/***************************************************
 * Helper class with helping methods for semantic check
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ***************************************************/
public class SemanticHelper {

    /**
     * Method that checks if expression constructed with defined constants or literals,
     * used for constants
     *        //int A := 5;              // ✓ literal
     *        //real PI := 3.14;         // ✓ literal
     *        //int B := +(A, 1);        // ✓ operator + constant
     *        //int C := -(B);           // ✓ unary minus with another constant
     *        //bool D := <(A, 10);      // ✓ comparison of constant and literal
     *        //
     *        //int E := x;              // ✗ x is not constant (variable, or it doesn't exist)
     *        //int F := addNumbers(1, 2); // ✗ cant call a function
     *        //int G := +(A, x);        // ✗ inside the operator is a variable
     *        //int H := Z;              // ✗ Z not declared yet
     *
     * @param node the node with expression we want to check
     * @return if the expression is fine true, else false
     **/
    public static boolean isCompileTimeConstant(IAstNode node) {
        if (node instanceof IntegerNode || node instanceof RealNode || node instanceof BooleanNode || node instanceof StringNode) {
            return true;
        }
        if (node instanceof UnaryMinusNode u) {
            return isCompileTimeConstant(u.expression);
        }
        if (node instanceof OperationNode o) {
            return o.operands.stream().allMatch(SemanticHelper::isCompileTimeConstant);
        }
        if (node instanceof TernaryNode o) {
            return isCompileTimeConstant(o.condition) && isCompileTimeConstant(o.falseExpr) && isCompileTimeConstant(o.trueExpr);
        }
        if (node instanceof ArrayUseNode a) {
            Symbol s = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(SymbolTable.GLOBAL_SCOPE, a.name);
            return isCompileTimeConstant(a.offset) && s != null && s.stype() == Symbol.SymbolType.CONSTANT;
        }
        if (node instanceof ArrayLiteralNode a) {
            return a.elements.stream().allMatch(SemanticHelper::isCompileTimeConstant);
        }
        if (node instanceof IdentificationNode id) {
            Symbol s = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(SymbolTable.GLOBAL_SCOPE, id.name);
            return s != null && s.stype() == Symbol.SymbolType.CONSTANT;
        }
        return false;
    }

    /**
     * Checks if the call is a call of a built-in procedure (not in the symbol table)
     *
     * @return true if the called procedure is built-in
     **/
    public static boolean isBuiltIn(String identifierName) {
        return identifierName.equalsIgnoreCase(Constants.READ_PROC)
                || identifierName.equalsIgnoreCase(Constants.WRITE_PROC)
                || identifierName.equalsIgnoreCase(Constants.LEN_PROC);
    }


}
