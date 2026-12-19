package cz.zcu.codegen;

import cz.zcu.ast.nodes.IAstNode;
import cz.zcu.ast.nodes.ProgramNode;
import cz.zcu.codegen.buildInMethods.ReadGenerator;
import cz.zcu.codegen.instructions.*;
import cz.zcu.symboltable.SymbolTable;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**************************************************************
 * Class for representing the code generator that creates code from a given AST tree, by going over it, so far only
 * string output
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 **************************************************************/
public class CodeGenerator {

	/** logger used for logging **/
	private static final Logger logger = LogManager.getLogger();

	/**
	 * Method that goes over the AST and generates PL/0 instructions form Pelisky language
	 *
	 * @param root root node of the AST
	 * @return PL/0 instructions in string
	 **/
	public String compile(IAstNode root) {
		logger.info("Starting semantic analysis");

		// start and process of recursive decent when doing semantic analysis
		try {
			root.analyze(SymbolTable.GLOBAL_SCOPE);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}

		logger.info("Semantic analysis finished");

		logger.debug("The top level element is: {}\n", root.getClass().getCanonicalName());
		if (!(root instanceof ProgramNode)) {
			logger.fatal("Top level statement is not declaration of program!");
			return "ERROR";
		}

        logger.info("The symbol table looks like this: {}", SymbolTable.SYMBOL_TABLE);

		var allInst = new ArrayList<Instruction<? extends Instruction.Par>>();
		// halt routine for stopping the program when the user puts wrong input, it has to be at
		// ReadGenerator.HALT_ADDRESS (2), so it goes right after these two instructions, the normal run jumps over it
		Label programStart = Label.addLabel("program_start");
		allInst.add(new JumpInstruction(new AddressPar(programStart)));     // address 1
		allInst.addAll(ReadGenerator.generateHaltRoutine());                // address 2, 3, 4
		allInst.add(new LabelInstruction(programStart));
		allInst.add(new IntInstruction(3));
		allInst.addAll(root.generate(SymbolTable.GLOBAL_SCOPE));   // process all code not just the code block
		// main return
		allInst.add(new RetInstruction());

		var result = new StringBuilder();
		for (var instr : allInst) {
			result.append(emitInstruction(instr));
		}
		return result.toString();
	}

	/**
	 * Method for getting instruction in string from instance of Instruction
	 *
	 * @param ins instance of the instruction
	 * @return instruction in string
	 **/
	public String emitInstruction(Instruction<? extends Instruction.Par> ins) {
		return switch (ins) {
			case LabelInstruction l -> String.format("%s\n", l.getPar().getString());
			default -> String.format("%s %d %s\n", ins.getOpcode(), ins.getLevel(), ins.getPar().getString());
		};
	}
}