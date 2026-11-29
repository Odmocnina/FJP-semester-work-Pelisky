package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.symboltable.SymbolTable;
import java.util.ArrayList;
import java.util.List;

/************************************************************
 * Represents one constant declaration in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ************************************************************/
public class ConstDeclNode implements IAstNode {

    /** type of the constant **/
    public final String type;

    /** name of the constant **/
    public final String name;

    /** the constant value or expression that gives the value **/
    public final IAstNode expression;

    /**
     * Creates a new node for the constant declaration
     *
     * @param type type of the declared constant
     * @param name name of the declared constant
     * @param expression value or expression giving the value of the constant
     **/
    public ConstDeclNode(String type, String name, IAstNode expression) {
        this.type = type;
        this.name = name;
        this.expression = expression;
    }

    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        // TODO: vložit do GLOBAL_SCOPE, zkontrolovat redeklaraci a typ výrazu
    }

    @Override
    public List<Instruction> generate(SymbolTable.Scope scope) {
        return new ArrayList<>(); // TODO
    }
}