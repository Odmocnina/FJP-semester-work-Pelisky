package cz.zcu.codegen.buildInMethods;

import cz.zcu.ast.nodes.IAstNodeExpression;
import cz.zcu.codegen.instructions.*;
import cz.zcu.symboltable.SymbolTable;
import cz.zcu.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/******************************************
 * Class for generating code for WriteLn built-in function
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public final class WriteLnGenerator {

    /** number of stack slots WriteLn needs for its temporary values (tmp + frac) **/
    public static final int TEMP_VARS_COUNT = 2;

    /**
     * Private constructor to prevent instantiation of this utility class.
     **/
    private WriteLnGenerator() {
    }

    /**
     * Generates code for the WriteLn built-in function.
     *
     * @param expr         the expression to be printed
     * @param scope        the current scope for analysis
     * @param startAddress the starting address for temporary variables, the block must have
     *                     {@link #TEMP_VARS_COUNT} slots allocated from this address
     * @return a list of instructions for printing the expression followed by a newline
     **/
    public static List<Instruction<? extends Instruction.Par>> generateWriteLn(IAstNodeExpression expr,
                                                                               SymbolTable.Scope scope,
                                                                               int startAddress) {

        List<Instruction<? extends Instruction.Par>> code = new ArrayList<>();
        int tmp = startAddress;       // holds the printed number
        int frac = startAddress + 1;  // holds the fractional part of a real number
        code.addAll(expr.generate(scope)); // value on top of the stack

        switch (expr.getExpressionResultType()) {
            case INT -> {
                // store the value in a temporary variable, so that we can use it multiple times
                code.add(new StoreInstruction(0, tmp));
                sign(code, tmp);  // look if it has - at start
                code.add(new LodInstruction(tmp));
                digits(code, tmp);
            }
            case REAL -> { // printing of real number
                int scale = Constants.REAL_NUMBERS_SCALE;
                int decimals = 0;

                // get number of decimals that the real number are multiplied by
                for (int s = scale; s > 1; s = s / 10) {
                    if (s % 10 != 0) {
                        throw new IllegalStateException("REAL_NUMBERS_SCALE must be a power of 10");
                    }
                    decimals++;
                }

                // store the value in a temporary variable, so that we can use it multiple times
                code.add(new StoreInstruction(0, tmp));
                sign(code, tmp);  // look if it has - at start

                if (decimals > 0) {
                    code.add(new LodInstruction(tmp));  // code for getting the fractional part of
                    // the number
                    code.add(new LitInstruction(scale));
                    code.add(new OperationInstruction(OperationPar.OPS.MOD)); // MOD
                    code.add(new StoreInstruction(0, frac));
                }


                code.add(new LodInstruction(tmp)); // load the original number on the stack
                code.add(new LitInstruction(scale));                   // load the scale on the stack
                code.add(new OperationInstruction(OperationPar.OPS.DIV)); // DIV
                digits(code, tmp);

                // print the fractional part of the number, if it is not 0
                if (decimals > 0) {
                    printChar(code, '.');
                    int pow = scale / 10;
                    for (int i = 0; i < decimals; i++) {
                        code.add(new LodInstruction(frac));
                        code.add(new LitInstruction(pow));
                        code.add(new OperationInstruction(OperationPar.OPS.DIV)); // DIV
                        code.add(new LitInstruction(10));
                        code.add(new OperationInstruction(OperationPar.OPS.MOD)); // MOD
                        code.add(new LitInstruction('0'));
                        code.add(new OperationInstruction(OperationPar.OPS.ADD)); // ADD
                        code.add(new WriteInstruction());
                        pow = pow / 10;
                    }
                }
            }
            case BOOL -> { // printing of boolean
                // label to identify the code for printing true/false
                Label falseLbl = Label.addLabel("bool_false");
                Label endLbl = Label.addLabel("bool_end");

                code.add(new CondJumpInstruction(new AddressPar(falseLbl)));  // 0 (false) -> jump to "false"
                printText(code, "true");
                code.add(new JumpInstruction(new AddressPar(endLbl)));       // jump to end (so that it doesn't print
                // false
                code.add(new LabelInstruction(falseLbl));
                printText(code, "false");

                code.add(new LabelInstruction(endLbl));
            }

            // TO-DO printing of string and arrays

            default -> throw new IllegalArgumentException(
                    "Cannot write expression of type " + expr.getExpressionResultType());
        }

        printChar(code, '\n');
        return code;
    }

    /**
     * If the number in tmp is negative, prints '-' and stores its absolute value back to tmp.
     *
     * @param code list of generated instructions
     * @param tmp  address of the variable holding the number
     **/
    private static void sign(List<Instruction<? extends Instruction.Par>> code, int tmp) {
        Label positive = Label.addLabel("sign_positive");

        code.add(new LodInstruction(tmp));
        code.add(new LitInstruction(0));
        code.add(new OperationInstruction(OperationPar.OPS.LES));        // tmp < 0 ? 1 : 0
        code.add(new CondJumpInstruction(new AddressPar(positive)));     // false (tmp >= 0) -> skip

        printChar(code, '-');
        code.add(new LodInstruction(tmp));
        code.add(new OperationInstruction(OperationPar.OPS.UMIN));
        code.add(new StoreInstruction(0, tmp));                // tmp = -tmp

        code.add(new LabelInstruction(positive));
    }

    /**
     * Prints a non-negative number from the top of the stack digit by digit.
     * Digits are pushed on the stack (the least significant first, -1 as a sentinel below them),
     * then popped (most significant first) and printed, so they come out in the right order.
     *
     * @param code list of generated instructions
     * @param tmp  address of the helper variable
     **/
    private static void digits(List<Instruction<? extends Instruction.Par>> code, int tmp) {
        int a = tmp; // [ZMĚNA 9] PŘED: int a = tmp.address();
        Label collect = Label.addLabel("digits_collect");
        Label print = Label.addLabel("digits_print");
        Label end = Label.addLabel("digits_end");

        // setup, store the number in tmp
        code.add(new StoreInstruction(0, a));
        // mark the end of the stack where will we now put the digits
        code.add(new LitInstruction(-1));

        // this goes over all digits of the number, and pushes them on the stack in reverse order
        // do {
        //     push (tmp % 10) to the stack;
        //     tmp = tmp / 10;
        // } while (tmp != 0);
        code.add(new LabelInstruction(collect));
        code.add(new LodInstruction(a));
        code.add(new LitInstruction(10));
        code.add(new OperationInstruction(OperationPar.OPS.MOD)); // get the last digit
        code.add(new LodInstruction(a));
        code.add(new LitInstruction(10));
        code.add(new OperationInstruction(OperationPar.OPS.DIV));  // modify the number, remove the last digit
        code.add(new StoreInstruction(0, a));
        code.add(new LodInstruction(a)); // store the new digit number in temp variable and load it
        code.add(new LitInstruction(0));
        code.add(new OperationInstruction(OperationPar.OPS.EQU));         // compare the current temp with 0, if it is 0, we are done
        code.add(new CondJumpInstruction(new AddressPar(collect)));       // 0, we are done, else jump to the start of
        // the loop

        // this prints the digits from the stack, until it finds the -1
        code.add(new LabelInstruction(print));
        code.add(new StoreInstruction(0, a));    // store the current value of the number in a temporary variable
        code.add(new LodInstruction(a));    // load the current value of the number
        code.add(new LitInstruction(0));
        code.add(new OperationInstruction(OperationPar.OPS.MEQ));         // look if the tmp >= 0
        code.add(new CondJumpInstruction(new AddressPar(end)));           // if its -1 jump to the end
        code.add(new LodInstruction(a));
        code.add(new LitInstruction('0'));              // make form one number a number character
        code.add(new OperationInstruction(OperationPar.OPS.ADD));
        code.add(new WriteInstruction());
        code.add(new JumpInstruction(new AddressPar(print)));

        code.add(new LabelInstruction(end));
    }

    /**
     * Prints a string character by character.
     *
     * @param code list of generated instructions
     * @param text string to print
     **/
    private static void printText(List<Instruction<? extends Instruction.Par>> code, String text) {
        for (char c : text.toCharArray()) {
            printChar(code, c);
        }
    }

    /**
     * Prints a single character.
     *
     * @param code list of generated instructions
     * @param c    character to print
     **/
    private static void printChar(List<Instruction<? extends Instruction.Par>> code, int c) {
        code.add(new LitInstruction(c));
        code.add(new WriteInstruction());
    }
}
