package cz.zcu;

import cz.zcu.ast.ASTBuilder;
import cz.zcu.ast.nodes.*;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import cz.zcu.CustomLangParser;
import cz.zcu.CustomLangLexer;
import org.antlr.v4.runtime.tree.ParseTree;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;

public class TestMain {

    public static class ThrowingErrorListener extends BaseErrorListener {
        public static final ThrowingErrorListener INSTANCE = new ThrowingErrorListener();

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine,
                                String msg, RecognitionException e) {
            throw new ParseCancellationException("Error on line: " + line + " (character " + charPositionInLine + "): " + msg);
        }
    }

    public static void main(String[] args) throws Exception {
        CharStream input = CharStreams.fromString("""
					Program HelloWorld;
					
					Code {
						var array-int-5 a := [];
					}""");

        CustomLangLexer lexer = new CustomLangLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(ThrowingErrorListener.INSTANCE);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CustomLangParser parser = new CustomLangParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(ThrowingErrorListener.INSTANCE);

        try {
            System.out.println("Parsing source code...");
            ParseTree tree = parser.program();

            // 1. Spuštění ASTBuilderu pro vytvoření AST
            ASTBuilder builder = new ASTBuilder();
            IAstNode astRoot = builder.visit(tree);
            System.out.println("AST successfully created!");

            // 2. Vizualizace AST v GUI okně
            SwingUtilities.invokeLater(() -> {
                JFrame frame = new JFrame("AST Tree - CustomLang");
                DefaultMutableTreeNode swingTreeRoot = buildSwingTree(astRoot);
                JTree jTree = new JTree(swingTreeRoot);

                // Rozbalit všechny uzly stromu při otevření
                for (int i = 0; i < jTree.getRowCount(); i++) {
                    jTree.expandRow(i);
                }

                frame.add(new JScrollPane(jTree));
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(500, 600);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            });

        } catch (ParseCancellationException e) {
            System.out.println("Compilation failed: " + e.getMessage());
        }
    }

    /**
     * Pomocná metoda pro převod IAstNode stromu na Swing DefaultMutableTreeNode
     */
    private static DefaultMutableTreeNode buildSwingTree(IAstNode node) {
        if (node == null) {
            return new DefaultMutableTreeNode("null");
        }

        if (node instanceof ProgramNode p) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("ProgramNode: " + p.programName);

            DefaultMutableTreeNode consts = new DefaultMutableTreeNode("Constants");
            p.constants.forEach(c -> consts.add(buildSwingTree(c)));
            root.add(consts);

            DefaultMutableTreeNode procs = new DefaultMutableTreeNode("Procedures");
            p.procedures.forEach(pr -> procs.add(buildSwingTree(pr)));
            root.add(procs);

            DefaultMutableTreeNode funcs = new DefaultMutableTreeNode("Functions");
            p.functions.forEach(f -> funcs.add(buildSwingTree(f)));
            root.add(funcs);

            DefaultMutableTreeNode code = new DefaultMutableTreeNode("Code");
            code.add(buildSwingTree(p.codeBlock));
            root.add(code);
            return root;
        } else if (node instanceof ConstDeclNode c) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("ConstDeclNode: " + c.type + " " + c.name);
            root.add(buildSwingTree(c.expression));
            return root;
        } else if (node instanceof FuncDeclNode f) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode(
                    "FuncDeclNode: " + f.name + f.parameters + ": " + f.returnType);
            root.add(buildSwingTree(f.body));
            return root;
        } else if (node instanceof ProcDeclNode pr) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode(
                    "ProcDeclNode: " + pr.name + pr.parameters);
            root.add(buildSwingTree(pr.body));
            return root;
        } else if (node instanceof ReturnNode r) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("ReturnNode");
            root.add(buildSwingTree(r.expression));
            return root;
        } else if (node instanceof BlockNode b) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("BlockNode");
            for (IAstNode statement : b.statements) {
                root.add(buildSwingTree(statement));
            }
            return root;
        } else if (node instanceof CallNode c) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("CallNode: " + c.identifierName + "()");
            for (IAstNode arg : c.arguments) {
                root.add(buildSwingTree(arg));
            }
            return root;
        } else if (node instanceof StringNode s) {
            return new DefaultMutableTreeNode("StringNode: \"" + s.value + "\"");
        } else if (node instanceof VarDeclNode v) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("VarDeclNode: " + v.type + " " + v.name);
            if (v.expression != null) {
                root.add(buildSwingTree(v.expression));
            } else {
                // Přidá vizuální uzel reprezentující chybějící hodnotu
                root.add(new DefaultMutableTreeNode("null (uninitialized)"));
            }
            return root;
        }

        // --- NOVĚ PŘIDÁNO PRO CYKLY A PODMÍNKY (OPRAVENO) ---

        else if (node instanceof ForNode f) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("ForNode: " + f.toExpression);

            DefaultMutableTreeNode initNode = new DefaultMutableTreeNode("Init:");
            initNode.add(buildSwingTree(f.initExpression));
            root.add(initNode);

            DefaultMutableTreeNode toNode = new DefaultMutableTreeNode("To:");
            toNode.add(buildSwingTree(f.toExpression));
            root.add(toNode);

            DefaultMutableTreeNode bodyNode = new DefaultMutableTreeNode("Body:");
            bodyNode.add(buildSwingTree(f.body));
            root.add(bodyNode);

            return root;
        } else if (node instanceof WhileNode w) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("WhileNode");

            DefaultMutableTreeNode condNode = new DefaultMutableTreeNode("Condition:");
            condNode.add(buildSwingTree(w.condition));
            root.add(condNode);

            DefaultMutableTreeNode bodyNode = new DefaultMutableTreeNode("Body:");
            bodyNode.add(buildSwingTree(w.body));
            root.add(bodyNode);

            return root;
        } else if (node instanceof IfElseNode i) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("IfElseNode");

            DefaultMutableTreeNode condNode = new DefaultMutableTreeNode("Condition:");
            condNode.add(buildSwingTree(i.condition));
            root.add(condNode);

            DefaultMutableTreeNode thenNode = new DefaultMutableTreeNode("ThenBlock:");
            thenNode.add(buildSwingTree(i.thenBlock));
            root.add(thenNode);

            if (i.elseBlock != null) {
                DefaultMutableTreeNode elseNode = new DefaultMutableTreeNode("ElseBlock:");
                elseNode.add(buildSwingTree(i.elseBlock));
                root.add(elseNode);
            }
            return root;
        } else if (node instanceof AssignNode a) {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("AssignNode: " + a.identifierName + " :=");
            root.add(buildSwingTree(a.expression));
            return root;
        } else if (node instanceof IntegerNode i) {
            return new DefaultMutableTreeNode("IntegerNode: " + i.value);
        } else if (node instanceof IdentificationNode i) {
            return new DefaultMutableTreeNode("IdentificationNode: " + i.name);
        }

        // --- KONEC PŘIDANÝCH ČÁSTÍ ---

        return new DefaultMutableTreeNode(node.getClass().getSimpleName());
    }
}