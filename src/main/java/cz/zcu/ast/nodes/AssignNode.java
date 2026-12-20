package cz.zcu.ast.nodes;

import cz.zcu.codegen.instructions.Instruction;
import cz.zcu.codegen.instructions.StoreInstruction;
import cz.zcu.exceptions.ConstantAssignException;
import cz.zcu.exceptions.TypeMismatchException;
import cz.zcu.exceptions.UnknownSymbolException;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/**************************************************
 * Class representing an assignment node in the abstract syntax tree (AST).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 **************************************************/
public class AssignNode implements IAstNode {

    /** The name of the variable being assigned to **/
    public String identifierName;

    /** The expression being assigned to the variable **/
    public IAstNodeExpression expression;

    /**
     * Creates a new assignment node with the given identifier name and expression.
     *
     * @param identifierName the name of the variable being assigned to
     * @param expression the expression being assigned to the variable
     **/
    public AssignNode(String identifierName, IAstNodeExpression expression) {
        this.identifierName = identifierName;
        this.expression = expression;
    }

    /**
     * Analyzes the assignment node by analyzing the expression on the right side of the assignment.
     *
     * @param tableOfCurrentScope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope tableOfCurrentScope) throws Exception {
        // try to find the symbol to which we want to assign
        Symbol symbol = SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.identifierName);

        // if the var we want to assign to doesn't exist throw exception
        if (symbol == null) {
            throw new UnknownSymbolException(this.identifierName);
        }

        // if the symbol represents constant throw exception
        if (symbol.stype() == Symbol.SymbolType.CONSTANT) {
            throw new ConstantAssignException(this.identifierName);
        }

        // is the assign is of read function then set the read type
        if (expression instanceof CallNode call && call.isRead()) {
            call.setReadTargetType(symbol.vtype());
        }

        // check the validity of expression on the right side of the assignment
        expression.analyze(tableOfCurrentScope);

        Symbol.VarType expected = symbol.vtype();
        Symbol.VarType actual = expression.getExpressionResultType();
        if (expected != actual) {
            throw new TypeMismatchException(expected.name(), actual.name());
        }
    }

    /**
     * Generates code for the assignment node by generating code for the expression on the right side of the assignment.
     *
     * @param tableOfCurrentScope the current scope for code generation
     * @return List of instructions
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope tableOfCurrentScope) {
        // generate code for the expression on the right side of the assignment
		var instr = new ArrayList<>(expression.generate(tableOfCurrentScope));
        instr.add(new StoreInstruction(0, SymbolTable.SYMBOL_TABLE.getSymbol(tableOfCurrentScope, this.identifierName).address()));
        return instr;
    }
}
