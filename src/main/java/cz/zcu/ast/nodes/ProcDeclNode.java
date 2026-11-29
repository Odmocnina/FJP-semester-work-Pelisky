package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.symboltable.SymbolTable;
import java.util.ArrayList;
import java.util.List;

/************************************************************
 * Represents one procedure declaration in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ************************************************************/
public class ProcDeclNode implements IAstNode {

    /** name of the procedure **/
    public final String name;

    /** list of parameters of the procedures **/
    public final List<Parameter> parameters;

    /** code of the procedure **/
    public final BlockNode body;

    /**
     * Creates a new node for representing the procedure declaration
     *
     * @param name name of the procedure
     * @param parameters parameters of the procedure
     * @param body code of the procedure
     **/
    public ProcDeclNode(String name, List<Parameter> parameters, BlockNode body) {
        this.name = name;
        this.parameters = parameters;
        this.body = body;
    }

    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        // TODO: pushScope(name), vložit parametry jako lokální proměnné, analyzovat body, popScope
    }

    @Override
    public List<Instruction> generate(SymbolTable.Scope scope) {
        return new ArrayList<>(); // TODO
    }
}