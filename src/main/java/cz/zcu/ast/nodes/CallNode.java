package cz.zcu.ast.nodes;

import cz.zcu.ast.ExpressionResult;
import cz.zcu.codegen.buildInMethods.LenGenerator;
import cz.zcu.codegen.buildInMethods.ReadGenerator;
import cz.zcu.codegen.buildInMethods.WriteLnGenerator;
import cz.zcu.codegen.instructions.*;
import cz.zcu.exceptions.*;
import cz.zcu.symboltable.Symbol;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.Constants;
import cz.zcu.utils.SemanticHelper;

import java.util.ArrayList;
import java.util.List;

/********************************************
 * Represents a function or procedure call in the abstract syntax tree (AST).
 * This node contains the name of the function or procedure being called and a list of arguments passed to it.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public class CallNode implements IAstNodeExpression {

    /** the name of the function or procedure being called **/
    public String identifierName;

    /** the list of arguments passed to the function or procedure **/
    public List<IAstNodeExpression> arguments;

    /**
     * type that read() should read, read() itself doesn't know it, it is set by the assignment / declaration
     * it is used in (the type of the target variable), unused for other calls
     **/
    private Symbol.VarType readTargetType;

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
            if (isRead()) {
                if (arguments.size() != 0) {
                    throw new IncorrectNumberOfArugumentsException("'" + identifierName + "' expects 0 argument, got " + arguments.size());
                }
                // read() has no arguments to analyze, it only needs the type set by the assignment / declaration
                if (readTargetType == null) {
                    throw new CompilerException("'" + identifierName + "()' can only be used as the right side of an assignment or declaration");
                }
                // only these types can be read (same as the ones WriteLn can print)
                if (readTargetType != Symbol.VarType.INT && readTargetType != Symbol.VarType.REAL
                        && readTargetType != Symbol.VarType.BOOL) {
                    throw new CompilerException("'" + identifierName + "()' cannot read a value of type " + readTargetType.name());
                }
                return;
            } else if (Constants.LEN_PROC.equals(this.identifierName)) {
                if (arguments.size() != 1) {
                    throw new IncorrectNumberOfArugumentsException("'" + identifierName + "' expects 1 argument, got " + arguments.size());
                }
                var arg = arguments.getFirst();
                if (arg instanceof IAstNodeArrayLit) {
                } else if (arg instanceof IdentificationNode n){
                    var s = SymbolTable.SYMBOL_TABLE.getSymbol(scope, n.name);
                    if (s == null) {
                        throw new UnknownSymbolException(n.name);
                    }
                    if (s.vtype() == Symbol.VarType.STR || (s.stype() == Symbol.SymbolType.ARRAY) || (s.stype() == Symbol.SymbolType.CONSTANT && s.value() instanceof IAstNodeArrayLit)) {
                    } else {
                        throw new CompilerException("Len operator can only be used on non-scalar types");
                    }
                } else {
                    throw new CompilerException("Len operator can only be used on non-scalar types");
                }
                return;
            } else {
                if (arguments.size() != 1) {
                    throw new IncorrectNumberOfArugumentsException("'" + identifierName + "' expects 1 argument, got " + arguments.size());
                }
                arguments.getFirst().analyze(scope);
                return;
            }
        }

        Symbol symbol = SymbolTable.SYMBOL_TABLE.getSymbol(SymbolTable.GLOBAL_SCOPE, this.identifierName);

        // if name of procedure/fuction was not found throw exception
        if (symbol == null) {
            throw new UnknownSymbolException(this.identifierName);
        }

        // if the call isn't to function or procedure throw exception
        if (symbol.stype() != Symbol.SymbolType.PROCEDURES && symbol.stype() != Symbol.SymbolType.FUNCTION) {
            throw new NotCallableException(this.identifierName);
        }

        // check for correct number of parameters for the function
        if (symbol.value() instanceof IAstNodeCallable callable) {
            // functions have an extra argument as a hack for returning a value, needs to be ignored here
            var paramoffset = symbol.stype() == Symbol.SymbolType.FUNCTION ? 1 : 0;
            var expParams = callable.getParams();
            if (arguments.size() != (expParams.size() - paramoffset)) {
                throw new IncorrectNumberOfArugumentsException("'" + this.identifierName + "' expects " + expParams.size()
                        + " arguments, got " + arguments.size());
            }

            // check arguments from left to right
            for (IAstNode arg : arguments) {
                arg.analyze(scope);
            }

            for (int i = 0; i < arguments.size(); i++) {
                var realval = arguments.get(i).getExpressionResultType();
                var expval = Symbol.VarType.valueOf(expParams.get(i+paramoffset).type().toUpperCase());
                if (expval != realval) {
                    throw new TypeMismatchException(expval.name(), realval.name());
                }
            }
        } else {
            throw new RuntimeException("Node in call expression is not callable (this shouldn't happen)");
        }
    }

    /**
     * Returns true if this is a call of the built-in read() function.
     *
     * @return true for read()
     **/
    public boolean isRead() {
        return Constants.READ_PROC.equals(this.identifierName);
    }

    /**
     * Sets the type read() should read, called by AssignNode / VarDeclNode before analyze().
     *
     * @param readTargetType type of the variable the read value is assigned to
     **/
    public void setReadTargetType(Symbol.VarType readTargetType) {
        this.readTargetType = readTargetType;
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
            if (isRead()) {
                instr.addAll(ReadGenerator.generateRead(this, BlockNode.getFrameTempAddress()));
            } else if (Constants.LEN_PROC.equals(this.identifierName)) {
				instr.add(LenGenerator.generateLenOperator(arguments.getFirst(), scope));
            } else {
                instr.addAll(WriteLnGenerator.generateWriteLn(arguments.getFirst(), scope,
                        BlockNode.getFrameTempAddress()));
            }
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

    /**
     * Returns the type of the expression. Also returns the type that the code should read when using read func.
     *
     * @return type of the expression
     **/
    @Override
    public Symbol.VarType getExpressionResultType() {
        if (isRead()) {
            return readTargetType;
        } else if (Constants.LEN_PROC.equals(this.identifierName)) {
            return Symbol.VarType.INT;
        }
        return SymbolTable.SYMBOL_TABLE.getSymbol(this.identifierName).vtype();
    }

    /**
     * Returns the result of the expression
     *
     * @param scope scope where the expression is done
     * @return the result of the expression
     * @throws NotConstexprException when someone tries to optimize calling of something different from len operator
     **/
    @Override
    public ExpressionResult getResult(SymbolTable.Scope scope) throws NotConstexprException {
        if (Constants.LEN_PROC.equals(this.identifierName)) {
            return new ExpressionResult(LenGenerator.getLen(this.arguments.getFirst(), scope));
        }
        throw new NotConstexprException("Only the len operator can be optimized");
    }
}
