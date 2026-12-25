package cz.zcu.SampleTest;

import cz.zcu.CustomLangLexer;
import cz.zcu.CustomLangParser;
import cz.zcu.Main;
import cz.zcu.ast.ASTBuilder;
import cz.zcu.ast.nodes.IAstNode;
import cz.zcu.codegen.CodeGenerator;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Compiles every program from the folders with valid and invalid sample programs and checks how the compiler
 * evaluated them: valid programs have to compile, invalid programs have to be rejected with an error.
 * At the end it prints a table with the result of every file (which phase failed and why).
 *
 * Folders: src/test/resources/samples/valid and src/test/resources/samples/invalid, files ending with .pel
 *
 * Every program is compiled in a fresh class loader, so it gets its own copy of all static fields of the compiler
 * (SymbolTable.SYMBOL_TABLE, BlockNode, Label counters...) and the programs can't affect each other.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
class CompilerSamplesTest {

    /** folder with programs that have to compile **/
    private static final Path VALID_DIR = Path.of("src/test/resources/samples/valid");

    /** folder with programs that have to be rejected **/
    private static final Path INVALID_DIR = Path.of("src/test/resources/samples/invalid");

    /** lines of the summary table printed after all tests **/
    private static final List<String> SUMMARY = new ArrayList<>();

    /**
     * Result of one compilation.
     *
     * @param phase   null if the program compiled, otherwise the phase where it failed (syntax, AST, semantic, codegen)
     * @param message error message (null if it compiled)
     * @param code    generated PL/0 code (null if it failed)
     **/
    record Result(String phase, String message, String code) {
        boolean ok() {
            return phase == null;
        }

        @Override
        public String toString() {
            return ok() ? "compiled (" + code.lines().count() + " lines of PL/0)" : phase + " error: " + message;
        }
    }

    static List<Path> validPrograms() throws IOException {
        return listPrograms(VALID_DIR);
    }

    static List<Path> invalidPrograms() throws IOException {
        return listPrograms(INVALID_DIR);
    }

    @ParameterizedTest(name = "valid: {0}")
    @MethodSource("validPrograms")
    void validProgramShouldCompile(Path file) throws IOException {
        Result result = compile(Files.readString(file));
        SUMMARY.add(String.format("%-4s %-8s %-35s %s", result.ok() ? "OK" : "FAIL", "valid",
                file.getFileName(), result));
        assertTrue(result.ok(), () -> file.getFileName() + " should compile, but: " + result);
    }

    @ParameterizedTest(name = "invalid: {0}")
    @MethodSource("invalidPrograms")
    void invalidProgramShouldBeRejected(Path file) throws IOException {
        Result result = compile(Files.readString(file));
        SUMMARY.add(String.format("%-4s %-8s %-35s %s", result.ok() ? "FAIL" : "OK", "invalid",
                file.getFileName(), result));
        assertFalse(result.ok(), () -> file.getFileName() + " should be rejected, but it compiled");
    }

    @AfterAll
    static void printSummary() {
        System.out.println();
        System.out.println("===== Compiler results =====");
        SUMMARY.forEach(System.out::println);
        System.out.println("============================");
    }

    /**
     * Compiles the program in a fresh class loader, so it starts with clean static state of the compiler
     * (the symbol table is static, without this the symbols of the previous program would still be there).
     *
     * @param program source code
     * @return result of the compilation
     **/
    static Result compile(String program) {
        try (URLClassLoader isolated = new URLClassLoader(compilerClassPath(), ClassLoader.getPlatformClassLoader())) {
            Class<?> testClass = isolated.loadClass(CompilerSamplesTest.class.getName());
            Method compile = testClass.getDeclaredMethod("compileInThisClassLoader", String.class);
            compile.setAccessible(true);
            String[] result = (String[]) compile.invoke(null, program);
            return new Result(result[0], result[1], result[2]);
        } catch (ReflectiveOperationException | IOException e) {
            throw new IllegalStateException("Could not load the compiler in a fresh class loader", e);
        }
    }

    /**
     * Classpath for the fresh class loader: everything the tests run with (compiler, ANTLR runtime, log4j...).
     *
     * @return URLs of the classpath entries
     **/
    private static URL[] compilerClassPath() throws MalformedURLException {
        Set<URL> urls = new LinkedHashSet<>();
        for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
            if (!entry.isBlank()) {
                urls.add(Path.of(entry).toAbsolutePath().toUri().toURL());
            }
        }
        // in case some runner doesn't put everything on java.class.path
        for (Class<?> c : List.of(CompilerSamplesTest.class, Main.class, CharStreams.class, LogManager.class)) {
            CodeSource source = c.getProtectionDomain().getCodeSource();
            if (source != null) {
                urls.add(source.getLocation());
            }
        }
        return urls.toArray(URL[]::new);
    }

    /**
     * Runs the whole compilation the same way as Main does and says where it stopped.
     * Called through reflection from {@link #compile(String)} inside the fresh class loader,
     * returns plain strings, because the Result class of the other class loader is a different class.
     *
     * @param program source code
     * @return {phase, message, code}, phase is null if the program compiled
     **/
    @SuppressWarnings("unused")
    private static String[] compileInThisClassLoader(String program) {
        // 1. lexer + parser
        CustomLangParser.ProgramContext tree;
        try {
            CustomLangLexer lexer = new CustomLangLexer(CharStreams.fromString(program));
            lexer.removeErrorListeners();
            lexer.addErrorListener(Main.ThrowingErrorListener.INSTANCE);

            CustomLangParser parser = new CustomLangParser(new CommonTokenStream(lexer));
            parser.removeErrorListeners();
            parser.addErrorListener(Main.ThrowingErrorListener.INSTANCE);

            tree = parser.program();
        } catch (ParseCancellationException e) {
            return new String[]{"syntax", e.getMessage(), null};
        }

        // 2. building the AST (e.g. too big integer literal)
        IAstNode ast;
        try {
            ast = new ASTBuilder().visit(tree);
        } catch (RuntimeException e) {
            return new String[]{"AST", describe(e), null};
        }

        // 3. semantic analysis + code generation
        try {
            String code = new CodeGenerator().compile(ast);
            if ("ERROR".equals(code)) {
                return new String[]{"semantic", "top level statement is not a program", null};
            }
            return new String[]{null, null, code};
        } catch (RuntimeException e) {
            // CodeGenerator wraps exceptions from analyze() into RuntimeException(cause)
            boolean fromAnalysis = e.getClass() == RuntimeException.class && e.getCause() != null;
            return new String[]{fromAnalysis ? "semantic" : "codegen", describe(e), null};
        }
    }

    /**
     * Name of the exception that really caused the error and its message.
     *
     * @param e caught exception
     * @return e.g. "TypeMismatch: expected INT, got REAL"
     **/
    private static String describe(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getClass().getSimpleName() + (root.getMessage() != null ? ": " + root.getMessage() : "");
    }

    /**
     * Lists all .pel files in the folder, sorted by name.
     *
     * @param dir folder with programs
     * @return paths of the programs
     **/
    private static List<Path> listPrograms(Path dir) throws IOException {
        try (var files = Files.list(dir)) {
            List<Path> programs = files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".pel"))
                    .sorted()
                    .toList();
            assertFalse(programs.isEmpty(), "No programs found in " + dir);
            return programs;
        }
    }
}