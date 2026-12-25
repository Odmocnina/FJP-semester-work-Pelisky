package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a repeat loop node in the abstract syntax tree (AST).
 * This node contains the condition for the repeat loop and the body of commands to execute while the condition is
 * false.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class RepeatNode implements IAstNode {

    /** condition for repeat cycle **/
    public IAstNodeExpression condition;

    /** commands in the repeat cycle **/
    public IAstNode body;

    /** The scope for the loop's condition */
    public SymbolTable.Scope myscope = null;
    /**
     * Creates a new repeat cycle node with the given condition and body.
     *
     * @param condition condition for do-while cycle
     * @param body commands in the do-while cycle
     **/
    public RepeatNode(IAstNodeExpression condition, IAstNode body) {
        this.condition = condition;
        this.body = body;
    }

    /**
     * Analyzes the repeat node by analyzing its condition and body.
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
     * Generates code for the repeat node by generating code for its condition and body.
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return instructions of repeat cycle
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
        LabelInstruction endlab = new LabelInstruction("repeatloopend");
        LabelInstruction startlab = new LabelInstruction("repeatloopstart");
        instr.add(startlab);
        instr.addAll(body.generate(tableOfCurrentScope));
        instr.addAll(condition.generate(tableOfCurrentScope));
        instr.add(new CondJumpInstruction(startlab.getPar()));  // false => repeat again
        instr.add(endlab);
        return instr;
    }
}