package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/************************************************************
 * Represents one function declaration in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ************************************************************/
public class FuncDeclNode extends ProcDeclNode {

    /** type that the function is returning **/
    public final String returnType;

    /**
     * Creates a new node for representing the function
     *
     * @param name name of the function
     * @param parameters parameters of the function
     * @param returnType return type of the function
     * @param body code of the function
     **/
    public FuncDeclNode(String name, List<Parameter> parameters, String returnType, BlockNode body) {
        super(name, parameters, body);
        this.returnType = returnType;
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