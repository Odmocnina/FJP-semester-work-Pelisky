package cz.zcu.codegen;

import cz.zcu.CustomLangLexer;
import cz.zcu.CustomLangParser;
import cz.zcu.Main;
import cz.zcu.ast.ASTBuilder;
import cz.zcu.ast.nodes.IAstNode;
import cz.zcu.exceptions.CompilerException;
import cz.zcu.symboltable.SymbolTable;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.TestAbortedException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ParserFuzzTest {

	static List<Path> programs() throws IOException {
		Path directory = Path.of(System.getProperty("fuzz.input.dir", "build/fuzz-inputs"));

		try (var files = Files.list(directory)) {
			var programs = files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".txt")).sorted().collect(Collectors.toList());

			assertFalse(programs.isEmpty(), "No fuzz inputs found");

			return programs;
		}
	}

	static List<Path> regressions() throws IOException {
		Path directory = Path.of("src/test/resources/failed-tests");

		try (var files = Files.list(directory)) {
			var programs = files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".txt")).sorted().collect(Collectors.toList());

			assertFalse(programs.isEmpty(), "No fuzz inputs found");

			return programs;
		}
	}

	@Tag("fuzz-regression")
	@ParameterizedTest(name = "{index}: {0}")
	@MethodSource("regressions")
	void regressionsShouldParse(Path file) throws IOException {
		String program = Files.readString(file);
		parse(program);
	}

	@Tag("fuzz")
	@ParameterizedTest(name = "{index}: {0}")
	@MethodSource("programs")
	void generatedProgramShouldParse(Path file) throws IOException {
		String program = Files.readString(file);
		parse(program);
	}

	private void parse(String program) {
		var lexer = new CustomLangLexer(CharStreams.fromString(program));

		lexer.removeErrorListeners();
		lexer.addErrorListener(Main.ThrowingErrorListener.INSTANCE);

		var parser = new CustomLangParser(new CommonTokenStream(lexer));

		parser.removeErrorListeners();
		parser.addErrorListener(Main.ThrowingErrorListener.INSTANCE);

		CustomLangParser.ProgramContext tree;
		try {
			tree = parser.program();
		} catch (ParseCancellationException e) { // TODO: more fine-grained errors
			throw new TestAbortedException();
		}

		IAstNode mytree;
		try {
			var visitor = new ASTBuilder();
			 mytree = visitor.visit(tree);
		} catch (ParseCancellationException e) { // TODO: more fine-grained errors
			throw new TestAbortedException();
		}
		try {
			mytree.analyze(SymbolTable.GLOBAL_SCOPE);
		} catch (Exception e) {
			if (e instanceof CompilerException) { // RuntimeException is an error in our code
				throw new TestAbortedException();
			}
			throw new RuntimeException(e);
		}


//		CodeGenerator codegen = new CodeGenerator();
//		var code = codegen.compile(mytree);

		assertEquals(Token.EOF, parser.getCurrentToken().getType(), "Parser did not consume the entire input");
	}
}