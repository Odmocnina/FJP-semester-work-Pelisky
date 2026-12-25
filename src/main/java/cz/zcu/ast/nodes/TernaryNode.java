package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.CondJumpInstruction;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.JumpInstruction;
import cz.zcu.codegen.instructions.LabelInstruction;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a ternary operator ?(condition, trueExpr, falseExpr) in the abstract syntax tree (AST).
 * Unlike the if-else statement, the ternary operator is an expression: exactly one of the two branches
 * is evaluated and its value is left on the stack as the result.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class TernaryNode implements IAstNodeExpression {

    /** condition of the ternary operator, must be bool **/
    public IAstNodeExpression condition;

    /** value used when the condition is true **/
    public IAstNodeExpression trueExpr;

    /** value used when the condition is false **/
    public IAstNodeExpression falseExpr;

    /** type of the result, known after analyze() **/
    private Symbol.VarType resultType;

    /**
     * Creates a new ternary node.
     *
     * @param condition the condition
     * @param trueExpr  the expression evaluated when the condition is true
     * @param falseExpr the expression evaluated when the condition is false
     **/
    public TernaryNode(IAstNodeExpression condition, IAstNodeExpression trueExpr, IAstNodeExpression falseExpr) {
        this.condition = condition;
        this.trueExpr = trueExpr;
        this.falseExpr = falseExpr;
    }

    /**
     * Analyzes the condition and both branches. The condition has to be bool and both branches
     * have to be of the same type, which then becomes the type of the whole expression.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        condition.analyze(tableOfCurrentScope);
        if (condition.getExpressionResultType() != Symbol.VarType.BOOL) {
            throw new TypeMismatchException(Symbol.VarType.BOOL.name().toLowerCase(),
                    condition.getExpressionResultType().name().toLowerCase());
        }

        trueExpr.analyze(tableOfCurrentScope);
        falseExpr.analyze(tableOfCurrentScope);

        Symbol.VarType trueType = trueExpr.getExpressionResultType();
        Symbol.VarType falseType = falseExpr.getExpressionResultType();
        if (trueType != falseType) {
            throw new TypeMismatchException(trueType.name().toLowerCase(), falseType.name().toLowerCase());
        }

        resultType = trueType;
    }

    /**
     * Returns the type of the value this expression produces (valid after analyze()).
     *
     * @return the result type
     **/
    @Override
    public Symbol.VarType getExpressionResultType() {
        return resultType;
    }

    /**
     * Generates code for the ternary operator. Same layout as if-else, but each branch
     * leaves exactly one value on the stack:
     * <p>
     * {@code
     *   [condition]
     *   JPC  elseLab        ; jump when the condition is false
     *   [trueExpr]
     *   JMP  endLab
     * elseLab:
     *   [falseExpr]
     * endLab:
     * }
     * </p>
     * @param tableOfCurrentScope the current scope for code generation
     * @return list of PL/0 instructions representing the ternary operator
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        var code = new ArrayList<>(condition.generate(tableOfCurrentScope));
        var trueCode = new ArrayList<>(trueExpr.generate(tableOfCurrentScope));
        var falseCode = new ArrayList<>(falseExpr.generate(tableOfCurrentScope));

        LabelInstruction elseLab = new LabelInstruction("ternelse");
        LabelInstruction endLab = new LabelInstruction("ternend");

        // condition false -> skip the true branch
        code.add(new CondJumpInstruction(elseLab.getPar()));

        // true branch, then jump over the false branch
        code.addAll(trueCode);
        code.add(new JumpInstruction(endLab.getPar()));

        // false branch
        code.add(elseLab);
        code.addAll(falseCode);

        code.add(endLab);
        return code;
    }

    /**
     * Evaluates the ternary expression at compile time.
     * Only the selected branch is evaluated, so the other one does not have to be a constant expression.
     *
     * @param scope scope in which the expression is evaluated
     * @return result of the true branch if the condition is true, otherwise result of the false branch
     * @throws NotConstexprException if the condition or the selected branch cannot be evaluated at compile time
     **/
    @Override
    public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
        return this.condition.getResult(scope).bool() ? this.trueExpr.getResult(scope) : this.falseExpr.getResult(scope);
    }
}