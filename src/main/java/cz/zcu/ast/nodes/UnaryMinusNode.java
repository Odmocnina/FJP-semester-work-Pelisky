package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.OperationInstruction;
import cz.zcu.codegen.instructions.OperationPar;
import cz.zcu.exceptions.NotConstexprException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a unary minus node in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class UnaryMinusNode implements IAstNodeExpression {

    /** The expression to be negated **/
    public IAstNodeExpression expression;

    /**
     * Creates a new UnaryMinusNode with the given expression.
     *
     * @param expression the inner expression node
     **/
    public UnaryMinusNode(IAstNodeExpression expression) {
        this.expression = expression;
    }

    /**
     * Analyzes the expression after the -
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        expression.analyze(tableOfCurrentScope);
        if (expression.getExpressionResultType() != Symbol.VarType.INT && expression.getExpressionResultType() != Symbol.VarType.REAL) {
            throw new TypeMismatchException(Symbol.VarType.INT.name(), expression.getExpressionResultType().name());
        }
    }

    /**
     * Add the instruction for unary minus
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        var instr = new ArrayList<>(expression.generate(tableOfCurrentScope));
        instr.add(new OperationInstruction(OperationPar.OPS.UMIN)); //
        return instr;
    }

    /**
     * Returns the type of the result, which is the same as the type of the negated expression.
     *
     * @return type of the expression result
     **/
    @Override
    public Symbol.VarType getExpressionResultType() {
        return this.expression.getExpressionResultType();
    }

    /**
     * Evaluates the expression at compile time and negates its value.
     *
     * @param scope scope in which the expression is evaluated
     * @return result with the negated value
     * @throws NotConstexprException if the expression cannot be evaluated at compile time
     * @throws RuntimeException      if the type of the expression is neither INT nor REAL,
     *                               e.g. because the node has not been analyzed yet
     **/
    @Override
    public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
        if (this.expression.getExpressionResultType() == Symbol.VarType.INT) {
            return new ExpressionResult(this.expression.getResult(scope).integer() * -1);
        } else if (this.expression.getExpressionResultType() == Symbol.VarType.REAL) {
            return new ExpressionResult(this.expression.getResult(scope).real() * -1);
        } else {
            throw new RuntimeException("UnaryMinusNode was not analyzed before asked to provide results");
        }
    }
}
