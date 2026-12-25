package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.NonScalarException;
import cz.zcu.exceptions.NotImplementedException;
import cz.zcu.exceptions.VariableRedeclarationException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import java.util.ArrayList;
import java.util.List;

/************************************************************
 * Represents one procedure declaration in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ************************************************************/
public class ProcDeclNode implements IAstNodeCallable {

    /** name of the procedure **/
    public String name;

    /** list of parameters of the procedures **/
    public List<Parameter> parameters;

    /** code of the procedure **/
    public BlockNode body;

    /** scope of the procedure (parameters), set in analyze **/
    protected SymbolTable.Scope procScope;

    /** label on the beginning of the procedure code, CAL jumps here **/
    public LabelInstruction entryLabel;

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
        this.entryLabel = new LabelInstruction("proc_" + name);
    }

    /**
     * Function that registers its label in the global scope, called for all procedures and function,
     * before semantic analysis
     *
     * @throws VariableRedeclarationException exception if the name of the procedure was already defined
     **/
    public void declare() throws Exception {
        var global = SymbolTable.GLOBAL_SCOPE;
        if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(global, this.name) != null) {
            throw new VariableRedeclarationException(this.name);
        }
        SymbolTable.SYMBOL_TABLE.putSymbol(global,
                new Symbol(this.name, Symbol.SymbolType.PROCEDURES, Symbol.VarType.VOID,-1, this));
    }

    /**
     * Creates the scope for the procedure, and check the input parameters
     *
     * @param scope the current scope for analysis
     * @throws VariableRedeclarationException if multiple paramters have the same name
     */
    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        // currentScope is GLOBAL here -> procedure scope is a
        // child of the global scope
        procScope = SymbolTable.SYMBOL_TABLE.pushScope(this.name);

        // number of parameters, used for calculating the address of the parameter on the stack
        int n = parameters.size();
        for (int i = 0; i < n; i++) {
            Parameter p = parameters.get(i);
            // check if 2 parameters don't have the same name
            if (SymbolTable.SYMBOL_TABLE.getSymbolLocalOnly(procScope, p.name()) != null) {
                throw new VariableRedeclarationException(p.name());
            }

            if (p.type().contains("array") || p.type().contains("str")) {
                throw new NonScalarException("parameters to procedures/functions");
            }
            // parameters are below the frame header: addresses -n, ..., -2, -1
            SymbolTable.SYMBOL_TABLE.putParameter(procScope, p.name(),
                    Symbol.VarType.valueOf(p.type().toUpperCase()), -(n - i));
        }

        body.analyze(procScope);   // BlockNode pushes its own block under procScope
        SymbolTable.SYMBOL_TABLE.popScope();
    }

    /**
     * Method for generation PL/0 instruction of the procedure, starts with label that marks the
     * start of procedure and RET instruction marks its end
     *
     * @param scope the current scope for code generation
     * @return code of the procedure
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope scope) {
        var instr = new ArrayList<Instruction<? extends Instruction.Par>>();
        instr.add(entryLabel);
        instr.add(new IntInstruction(3 )); // header of the method (SL - static link (adress of the top of the
        // stack used for the method), DL - dynamic link (top of the stack of the method that called this method),
        // RA - return address(adress of the instruction after the call instruction))
        instr.addAll(body.generate(procScope));
        instr.add(new RetInstruction());
        return instr;
    }

    /**
     * Returns the parameters of the procedure.
     *
     * @return list of the parameters in the order they were declared
     **/
    @Override
    public List<Parameter> getParams() {
        return this.parameters;
    }

    /**
     * Returns the address of the procedure, used as the target of the CAL instruction.
     *
     * @return parameter with the address of the entry label
     **/
    @Override
    public AddressPar getLabel() {
        return this.entryLabel.getPar();
    }
}