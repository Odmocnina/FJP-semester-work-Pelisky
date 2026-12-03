package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.JumpInstruction;
import cz.zcu.codegen.instructions.LabelInstruction;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a program node in the abstract syntax tree (AST).
 * This node contains the name of the program and its code block. This is the declaration of the program name at the
 * beginning of the program, and the code block contains all the commands that are part of the program.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class ProgramNode implements IAstNode {

    /** name of the program (string after program key word) **/
    public String programName;

    /** block with constants definition **/
    public List<ConstDeclNode> constants;

    /** block with definition of procedures **/
    public List<ProcDeclNode> procedures;

    /** block with definition of fuctions **/
    public List<FuncDeclNode> functions;

    /** code block of the program **/
    public IAstNode codeBlock;

    /**
     * Creates a new ProgramNode with the given program name and code block, with programs code inside.
     *
     * @param programName the name of the program
     * @param codeBlock the code block of the program
     **/
    public ProgramNode(String programName,
                       List<ConstDeclNode> constants,
                       List<ProcDeclNode> procedures,
                       List<FuncDeclNode> functions,
                       IAstNode codeBlock) {
        this.programName = programName;
        this.constants = constants;
        this.procedures = procedures;
        this.functions = functions;
        this.codeBlock = codeBlock;
    }

    /**
     * Analyzes the program node by analyzing its code block.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        for (ConstDeclNode c : constants) {
            c.analyze(SymbolTable.GLOBAL_SCOPE);
        }
        for (ProcDeclNode p : procedures) {
            p.declare();
        }
        for (ProcDeclNode p : procedures) {
            p.analyze(SymbolTable.GLOBAL_SCOPE);
        }
        for (FuncDeclNode f : functions) {
            f.declare();
        }
        for (FuncDeclNode f : functions) {
            f.analyze(SymbolTable.GLOBAL_SCOPE);
        }
        if (codeBlock != null) {
            codeBlock.analyze(tableOfCurrentScope);
        }
    }

    /**
     * Generates code for the program node by generating code for its code block.
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return instructions of the program
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
        LabelInstruction mainLabel = new LabelInstruction("main");

        // add main label for the start of the program
        instr.add(new JumpInstruction(mainLabel.getPar()));   // přeskočit kód procedur
        for (ProcDeclNode p : procedures) {
            instr.addAll(p.generate(SymbolTable.GLOBAL_SCOPE));
        }
        for (FuncDeclNode f : functions) {
            instr.addAll(f.generate(SymbolTable.GLOBAL_SCOPE));
        }
        instr.add(mainLabel);

        if (codeBlock != null) {
            instr.addAll(codeBlock.generate(tableOfCurrentScope));
        }

        return instr;
    }
}