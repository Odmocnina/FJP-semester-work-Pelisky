package cz.zcu.ast.nodes;

// this is for the tmp variables used in WriteLn
import cz.zcu.codegen.buildInMethods.ReadGenerator;
import cz.zcu.codegen.buildInMethods.WriteLnGenerator;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.IntInstruction;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/********************************************
 * Represents a block of code in the abstract syntax tree (AST).
 * This node contains a list of statements that are part of the block.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class BlockNode implements IAstNode {

    /** List of commands that are in the block **/
    public List<IAstNode> statements = new ArrayList<>();

    /** the scope of the block, used for semantic analysis **/
    private SymbolTable.Scope myscope = null;

    /** depth of nested blocks during code generation, 0 = outermost block of a frame (program/procedure body)
        this is because the block itself doesn't know if its is a method, if, or cycle block, but the right to reserve
        space for temporary variables use for WriteLn is only of the most up block **/
    private static int generateDepth = 0;

    /** address of the slots for built-in temporaries reserved by the outermost block of the current frame **/
    private static int frameTempAddress = -1;

    /** Max of needed temp values for build in methods **/
    public static final int BUILTIN_TEMP_VARS_COUNT = Math.max(WriteLnGenerator.TEMP_VARS_COUNT,
                                                                ReadGenerator.TEMP_VARS_COUNT);

    /**
     * Returns the address from which the outermost block of the current frame reserved, used by the WriteLn
     * method to know where it can store its temporary values.
     * {@link WriteLnGenerator#TEMP_VARS_COUNT} slots for temporaries of built-in functions.
     *
     * @return first reserved address
     **/
    public static int getFrameTempAddress() {
        if (frameTempAddress < 0) {
            throw new IllegalStateException("No temporary space reserved (built-in call outside of a block?)");
        }
        return frameTempAddress;
    }

    /**
     * Function for checking the semantic of the block of code, checks the semantic of all commands in it
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        // Block itself cannot be wrong that is chacked by the grammar, commands in it might be
        myscope = SymbolTable.SYMBOL_TABLE.pushScope();
        // analyze and connect in the right order
        for (IAstNode statement : statements) {
            statement.analyze(myscope);
        }
        // but extract all declarations to the top for codegen for easier access
        // and assign addresses
        statements.sort(Comparator.comparing((node) -> !(node instanceof VarDeclNode)));
        for (int i = 0; i < statements.size(); i++) {
            var stat = statements.get(i);
            if (!(stat instanceof VarDeclNode)) {
                break;
            }
            ((VarDeclNode) stat).address = i+3; // first three are SB,DB and PC
        }
        SymbolTable.SYMBOL_TABLE.popScope();
    }

    /**
     * Function for generation of the PL/0 assembler instructions
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        // Block itself does nothing, commands in it may do something
        var instr = new ArrayList<Instruction<? extends  Instruction.Par>>();
        var nodecls = statements.stream().filter(node -> (node instanceof VarDeclNode)).mapToInt(node -> {
            VarDeclNode n = (VarDeclNode) node;
            if (n.type.startsWith("array")) {
                var arrsym = SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(myscope, n.name);
                if (arrsym == null) {
                    throw new RuntimeException("Array in block did not have matchig declaration");
                } else {
                    if (arrsym.value() instanceof IntegerNode i) {
                        return i.value; // size taken up by array
                    } else {
                        throw new RuntimeException("Array symbol table entry had incorrect size Node");
                    }
                }
            } else {
                return 1;
            }
        }).sum();

        // this entire thing is to handle the WriteLn built-in function, which needs to reserve some temporary space on
        // the stack for its operation

        // check if we are in the outermost block of a frame (program/procedure body)
        boolean frameRoot = generateDepth == 0;
        // if we are, then we need to reserve space for WriteLn temporaries, otherwise not
        // if the block isn't of the writeln instruction, then the INT is still +5 bigger but that hopefully shouldn't
        // be a problem, since its always freed at the end
        int temps = frameRoot ? BUILTIN_TEMP_VARS_COUNT : 0;
        int allocated = nodecls + temps;
        int savedTempAddress = frameTempAddress;
        if (frameRoot) {
            frameTempAddress = 3; // first free address after SB, DB, PC, declared variables are after
        }

        // allocate the nodecls and the WriteLn temporaries if we are in the outermost block of a frame
        instr.add(new IntInstruction(allocated));

        // generate the instructions of the block and decrement the depth of the block, so that the next block knows if
        // it is the outermost or not
        generateDepth++;
        try {
            for (IAstNode statement : statements) {
                instr.addAll(statement.generate(myscope));
            }
        } finally {
            generateDepth--;
            frameTempAddress = savedTempAddress;
        }

        instr.add(new IntInstruction(-allocated));
        return instr;
    }
}
