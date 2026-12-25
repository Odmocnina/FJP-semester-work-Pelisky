package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a do-while loop node in the abstract syntax tree (AST).
 * This node contains the condition for the do-while loop and the body of commands to execute while the condition is true.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class DoWhileNode implements IAstNode {

    /** condition for do-while **/
    public IAstNodeExpression condition;

    /** commands in the do-while **/
    public IAstNode body;

    /** The scope for the loop's condition */
    public SymbolTable.Scope myscope = null;
    /**
     * Creates a new do-while node with the given condition and body.
     *
     * @param condition condition for do-while cycle
     * @param body commands in the do-while cycle
     **/
    public DoWhileNode(IAstNodeExpression condition, IAstNode body) {
        this.condition = condition;
        this.body = body;
    }

    /**
     * Analyzes the do-while node by analyzing its condition and body.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        myscope = SymbolTable.SYMBOL_TABLE.pushScope();
        body.analyze(myscope);     // check if the code inside is ok
        condition.analyze(myscope); // check if condition is ok
        SymbolTable.SYMBOL_TABLE.popScope();
        if (condition.getExpressionResultType() != Symbol.VarType.BOOL) {
            throw new TypeMismatchException(Symbol.VarType.BOOL.name(),  condition.getExpressionResultType().name());
        }
    }

    /**
     * Generates code for the do-while node by generating code for its condition and body.
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return instructions of do-while cycle
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
        LabelInstruction endlab = new LabelInstruction("dowhileloopend");
        LabelInstruction startlab = new LabelInstruction("dowhileloopstart");
        instr.add(startlab);
        // first the body of the cycle then the condition
        instr.addAll(body.generate(myscope));
        // needs to be rechecked every time
        instr.addAll(condition.generate(myscope));
        instr.add(new CondJumpInstruction(endlab.getPar()));
        instr.add(new JumpInstruction(startlab.getPar()));
        instr.add(endlab);
        return instr;
    }
}