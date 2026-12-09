package cz.zcu.ast.nodes;

import cz.zcu.codegen.buildInMethods.WriteLnGenerator;
import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.IncorrectNumberOfAruguments;
import cz.zcu.exceptions.TypeMismatch;
import cz.zcu.exceptions.UnknownSymbol;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.SemanticHelper;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a function or procedure call in the abstract syntax tree (AST).
 * This node contains the name of the function or procedure being called and a list of arguments passed to it.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
public class CallNode implements IAstNodeExpression {

    /** the name of the function or procedure being called **/
    public String identifierName;

    /** the list of arguments passed to the function or procedure **/
    public List<IAstNodeExpression> arguments;

    /**
     * Creates a new call node with the given identifier name and list of arguments.
     *
     * @param identifierName the name of the function or procedure being called
     * @param arguments the list of arguments passed to the function or procedure
     **/
    public CallNode(String identifierName, List<IAstNodeExpression> arguments) {
        this.identifierName = identifierName;
        this.arguments = arguments;
    }

    /**
     * Analyzes the call node by analyzing its arguments.
     *
     * @param scope the current scope for analysis
     * @throws Exception if an error occurs during analysis
     **/
    @Override
    public void analyze(SymbolTable.Scope scope) throws Exception {
        // in case of build in functions - WriteLn, ReadLn
        if (SemanticHelper.isBuiltIn(this.identifierName)) {
            if (arguments.size() != 1) {
                throw new IncorrectNumberOfAruguments("'" + identifierName + "' expects 1 argument, got " + arguments.size());
            }
            arguments.getFirst().analyze(scope);
            return;
        }

        Symbol symbol = SymbolTable.SYMBOL_TABLE.getSymbol(SymbolTable.GLOBAL_SCOPE, this.identifierName);

        // if name of procedure/fuction was not found throw exception
        if (symbol == null) {
            throw new UnknownSymbol(this.identifierName);
        }

        // if the call isn't to function or procedure throw exception
        if (symbol.stype() != Symbol.SymbolType.PROCEDURES && symbol.stype() != Symbol.SymbolType.FUNCTION) {
            throw new Exception("'" + this.identifierName + "' is not a procedure or function");
        }

        // check for correct number of parameters for the function
        if (symbol.value() instanceof IAstNodeCallable callable) {
            // functions have an extra argument as a hack for returning a value, needs to be ignored here
            var paramoffset = symbol.stype() == Symbol.SymbolType.FUNCTION ? 1 : 0;
            var expParams = callable.getParams();
            if (arguments.size() != (expParams.size() - paramoffset)) {
                throw new IncorrectNumberOfAruguments("'" + this.identifierName + "' expects " + expParams.size()
                        + " arguments, got " + arguments.size());
            }

            for (int i = 0; i < arguments.size(); i++) {
                var realval = arguments.get(i).getExpressionResultType();
                var expval = Symbol.VarType.valueOf(expParams.get(i+paramoffset).type().toUpperCase());
                if (expval != realval) {
                    throw new TypeMismatch(expval.name(), realval.name());
                }
            }

            // check arguments from left to right
            for (IAstNode arg : arguments) {
                arg.analyze(scope);
            }
        } else {
            throw new RuntimeException("Node in call expression is not callable (this shouldn't happen)");
        }
    }

    /**
     * Generates code for the call node by generating code for its arguments.
     *
     * @param scope the current scope for code generation
     * @return list of PL/0 instructions for the call
     **/
    @Override
    public List<Instruction<? extends Instruction.Par>> generate(SymbolTable.Scope scope) {
        ArrayList<Instruction<? extends Instruction.Par>> instr = new ArrayList<>();
        // in case of build in functions - WriteLn, ReadLn
        if (SemanticHelper.isBuiltIn(this.identifierName)) {
            // to do - give a branch for read
            instr.addAll(WriteLnGenerator.generateWriteLn(arguments.getFirst(), scope,
                    BlockNode.getFrameTempAddress()));
            return instr;
        }

        Symbol symbol = SymbolTable.SYMBOL_TABLE.getSymbol(scope, this.identifierName);
        if (symbol.value() instanceof IAstNodeCallable callable) {
            int n = arguments.size();

            if (symbol.stype() == Symbol.SymbolType.FUNCTION) {
                // prepare return value, this must not be added to arguments, since it would get cleaned up
                instr.add(new LitInstruction(0));
            }
            // skip the space for the header (SB, DB, return address) of the new frame
            //   instr.add(new IntInstruction(3));
            // process parameters
            for (IAstNode arg : arguments) {
                instr.addAll(arg.generate(scope));
            }
            // move the top of the stack back, the values stay there, CAL writes the header below them
            //   instr.add(new IntInstruction(-(3 + n)));
            instr.add(new CalInstruction(callable.getLabel()));
            instr.add(new IntInstruction(-n)); // remove the parameters from the stack

            return instr;

        } else {
            throw new RuntimeException("Node in call expression is not callable (this shouldn't happen)");
        }
    }

    @Override
    public Symbol.VarType getExpressionResultType() {
        return SymbolTable.SYMBOL_TABLE.getSymbol(this.identifierName).vtype();
    }
}
