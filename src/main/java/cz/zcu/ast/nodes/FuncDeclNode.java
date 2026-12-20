package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.IntInstruction;
import cz.zcu.codegen.instructions.RetInstruction;
import cz.zcu.exceptions.VariableRedeclarationException;
import cz.zcu.symboltable.Symbol;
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
        // return is a reserved keyword so we know it can't be used as another parameter name
        this.parameters.addFirst(new Parameter("return", returnType));
    }

    @Override
    public void declare() {
        var global = SymbolTable.GLOBAL_SCOPE;
        if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(global, this.name) != null) {
            throw new VariableRedeclarationException(this.name);
        }
        SymbolTable.SYMBOL_TABLE.putSymbol(global,
                new Symbol(this.name, Symbol.SymbolType.FUNCTION, Symbol.VarType.valueOf(returnType.toUpperCase()),-1, this));
    }

    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope scope) {
        var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
        instr.add(entryLabel);
        instr.add(new IntInstruction(3 ));
        instr.addAll(body.generate(procScope));

        instr.add(new RetInstruction());
        return instr;
    }
}