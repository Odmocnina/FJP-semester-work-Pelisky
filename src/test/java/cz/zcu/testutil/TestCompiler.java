package cz.zcu.testutil;

import cz.zcu.CustomLangLexer;
import cz.zcu.CustomLangParser;
import cz.zcu.Main;
import cz.zcu.ast.ASTBuilder;
import cz.zcu.ast.nodes.IAstNode;
import cz.zcu.codegen.CodeGenerator;
import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.symboltable.SymbolTable;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/********************************************
 * Helpers for the tests: parsing, compiling and running small programs.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public final class TestCompiler {

    /** counter for unique names, procedures, functions and constants stay in the global scope between tests **/
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestCompiler() {
    }

    /**
     * Unique identifier, so that global symbols of different tests don't collide.
     *
     * @param prefix start of the name
     * @return e.g. "f17"
     **/
    public static String unique(String prefix) {
        return prefix + COUNTER.incrementAndGet();
    }

    /**
     * Returns the symbol table back to the global scope (a failed analysis can leave inner scopes open).
     **/
    public static void resetScopes() {
        while (SymbolTable.SYMBOL_TABLE.popScope() != SymbolTable.GLOBAL_SCOPE) {
            // pop until we are back in the global scope
        }
    }

    /**
     * New empty scope for testing single nodes.
     *
     * @return fresh scope under the global scope
     **/
    public static SymbolTable.Scope freshScope() {
        resetScopes();
        return SymbolTable.SYMBOL_TABLE.pushScope(SymbolTable.GLOBAL_SCOPE, unique("test"));
    }

    /**
     * Parses the program and builds the AST.
     *
     * @param source source code
     * @return root of the AST
     **/
    public static IAstNode parse(String source) {
        CustomLangLexer lexer = new CustomLangLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(Main.ThrowingErrorListener.INSTANCE);
        CustomLangParser parser = new CustomLangParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(Main.ThrowingErrorListener.INSTANCE);
        return new ASTBuilder().visit(parser.program());
    }

    /**
     * Parses and compiles the program to PL/0.
     *
     * @param source source code
     * @return generated PL/0 code
     **/
    public static String compile(String source) {
        resetScopes();
        try {
            return new CodeGenerator().compile(parse(source));
        } finally {
            resetScopes();
        }
    }

    /**
     * Compiles the program and runs it in the test interpreter.
     *
     * @param source source code
     * @param input  input for read()
     * @return output of the program
     **/
    public static String run(String source, String input) {
        return Pl0Machine.run(compile(source), input);
    }

    /**
     * Compiles the program and runs it without any input.
     *
     * @param source source code
     * @return output of the program
     **/
    public static String run(String source) {
        return run(source, "");
    }

    /**
     * Converts generated instructions to text, the same way the CodeGenerator prints them.
     *
     * @param code generated instructions
     * @return one instruction per line
     **/
    public static String emit(List<Instruction<? extends Instruction.Par>> code) {
        CodeGenerator generator = new CodeGenerator();
        StringBuilder text = new StringBuilder();
        for (Instruction<? extends Instruction.Par> instruction : code) {
            text.append(generator.emitInstruction(instruction));
        }
        return text.toString();
    }

    /**
     * Wraps statements into a minimal program.
     *
     * @param statements statements of the Code block
     * @return whole program
     **/
    public static String program(String statements) {
        return "Program " + unique("P") + ";\nCode {\n" + statements + "\n}\n";
    }
}
