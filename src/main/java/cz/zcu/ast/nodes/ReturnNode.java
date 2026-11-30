package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.symboltable.SymbolTable;
import java.util.ArrayList;
import java.util.List;


public class ReturnNode implements IAstNode {
    public final IAstNode expression;

    public ReturnNode(IAstNode expression) {
        this.expression = expression;
    }

    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        // TODO: zkontrolovat, že jsme ve funkci (ne v proceduře / Code)
    }

    @Override
    public List<Instruction> generate(SymbolTable.Scope scope) {
        return new ArrayList<>(); // TODO
    }
}