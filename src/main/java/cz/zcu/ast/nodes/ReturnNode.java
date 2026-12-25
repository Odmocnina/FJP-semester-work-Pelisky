package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.RetInstruction;
import cz.zcu.codegen.instructions.StoreInstruction;
import cz.zcu.exceptions.MisplacedReturnException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * AST node representing a return statement of a function
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class ReturnNode implements IAstNode {

    /** expression whose value is returned from the function **/
    public final IAstNodeExpression expression;

    /**
     * Creates a new return node.
     *
     * @param expression expression whose value is returned
     **/
    public ReturnNode(IAstNodeExpression expression) {
        this.expression = expression;
    }

    /**
     * Checks that the return statement is inside a function and that the returned value has the correct type.
     *
     * @param scope scope in which the return statement is located
     * @throws MisplacedReturnException if the return statement is outside a function
     * @throws TypeMismatchException    if the type of the value differs from the return type of the function
     * @throws Exception                if the analysis of the returned expression fails
     **/
    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        // the return symbol is used for returning values from functions
        // which is the only place a return statement is allowed
        var retsym = SymbolTable.SYMBOL_TABLE.getSymbol("return");
        if (retsym == null) {
            throw new MisplacedReturnException();
        }
        if (retsym.stype() != Symbol.SymbolType.VARIABLE) {
            throw new RuntimeException("The 'return' symbol for returning a value from a function was not a variable somehow???");
        }

        // analyze the returned expression (variables in it get their symbols, types are checked)
        this.expression.analyze(scope);

        // the returned value has to have the return type of the function
        if (this.expression.getExpressionResultType() != retsym.vtype()) {
            throw new TypeMismatchException(retsym.vtype().name(), this.expression.getExpressionResultType().name());
        }
    }

    /**
     * Generates instructions that evaluate the expression, store its value as the return value and leave the function.
     *
     * @param scope scope in which the return statement is located
     * @return list of the generated instructions
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope scope) {
        var ret = SymbolTable.SYMBOL_TABLE.getSymbol(scope, "return");
        var instr = new ArrayList<>(this.expression.generate(scope));
        instr.add(new StoreInstruction(ret.level(), ret.address()));
        instr.add(new RetInstruction()); // this is so that recursion doesn't cycle
        return instr;
    }
}