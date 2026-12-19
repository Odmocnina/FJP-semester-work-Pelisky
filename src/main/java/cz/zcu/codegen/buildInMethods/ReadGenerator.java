package cz.zcu.codegen.buildInMethods;

import cz.zcu.ast.nodes.IAstNodeExpression;
import cz.zcu.codegen.instructions.*;
import cz.zcu.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/******************************************
 * Class for generating code for the read() built-in function (the opposite of WriteLn).
 * Reads characters from the input one by one with REA and converts them to a value
 * of the requested type, which is left on top of the stack.
 * Behaves similarly to Pascal's read: leading whitespace is skipped, then the value is read
 * until the first character that does not belong to it (that character is consumed).
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public final class ReadGenerator {

    /** number of stack slots read() needs for its temporary values (c, result, neg, frac, pow) **/
    public static final int TEMP_VARS_COUNT = 5;

    /** first character that is not considered whitespace (' ' + 1) **/
    private static final int FIRST_NON_WS = ' ' + 1;

    /** label of the halt routine, jumping to it stops the program (used when the user puts wrong input) **/
    public static final Label HALT_LABEL = Label.addLabel("halt");

    /** address of the halt routine, CodeGenerator places it right after "INT 0 3" and "JMP 0 @program_start" **/
    public static final int HALT_ADDRESS = 1;

    /** offset of the return address (PC) in the header of a stack frame (SB = 0, DB = 1, PC = 2) **/
    private static final int FRAME_RETURN_PC = 2;

    /**
     * Private constructor to prevent instantiation of this utility class.
     **/
    private ReadGenerator() {
    }

    /**
     * Generates the halt routine, that stops the program from any depth of procedure calls.
     * The simulator ends the program only on RET in the main frame (base 0), so in a procedure the routine sets
     * the return address of the current frame to itself and returns. Every RET from a procedure lands back in this
     * routine in the frame of the caller, until it gets to the main frame, where the RET ends the program.
     * The main frame is recognized by its return address 0 (a procedure always returns somewhere after a CAL),
     * there the return address is not overwritten, so the simulator doesn't print a warning.
     * CodeGenerator must place it at {@link #HALT_ADDRESS}.
     *
     * @return instructions of the halt routine
     **/
    public static List<Instruction<? extends Instruction.Par>> generateHaltRoutine() {
        List<Instruction<? extends Instruction.Par>> code = new ArrayList<>();
        Label doReturn = Label.addLabel("halt_return");

        code.add(new LabelInstruction(HALT_LABEL));
        code.add(new LodInstruction(FRAME_RETURN_PC));                 // return address of this frame
        code.add(new CondJumpInstruction(new AddressPar(doReturn)));   // 0 -> main frame, just end the program
        code.add(new LitInstruction(HALT_ADDRESS));
        code.add(new StoreInstruction(0, FRAME_RETURN_PC));            // procedure: return into the halt routine again
        code.add(new LabelInstruction(doReturn));
        code.add(new RetInstruction());
        return code;
    }

    /**
     * Places the error label, prints the error message and stops the program.
     *
     * @param code    list of generated instructions
     * @param error   label the invalid input jumps to
     * @param message message to print
     **/
    private static void errorAndHalt(List<Instruction<? extends Instruction.Par>> code, Label error, String message) {
        code.add(new LabelInstruction(error));
        printText(code, message);
        code.add(new JumpInstruction(new AddressPar(HALT_LABEL)));
    }

    /**
     * Jumps to the error label if c is not a digit (used to make sure there is at least one digit).
     *
     * @param code  list of generated instructions
     * @param c     address of the variable with the current character
     * @param error label to jump to when c is not a digit
     **/
    private static void requireDigit(List<Instruction<? extends Instruction.Par>> code, int c, Label error) {
        isDigit(code, c);
        code.add(new CondJumpInstruction(new AddressPar(error)));   // not a digit -> error
    }

    /**
     * Jumps to the error label if c is not whitespace, so the value has to end right there
     * (e.g. "12a" or "3.5" for int is not valid).
     *
     * @param code  list of generated instructions
     * @param c     address of the variable with the character right after the value
     * @param error label to jump to when something else follows
     **/
    private static void requireWordEnd(List<Instruction<? extends Instruction.Par>> code, int c, Label error) {
        code.add(new LodInstruction(c));
        code.add(new LitInstruction(FIRST_NON_WS));
        code.add(new OperationInstruction(OperationPar.OPS.LES));   // c < '!' -> whitespace, the value ended
        code.add(new CondJumpInstruction(new AddressPar(error)));   // something else follows -> error
    }

    /**
     * Reads a boolean, the input must be exactly the word "true" or "false" followed by whitespace,
     * anything else prints an error message and stops the program.
     * Leaves 1 (true) or 0 (false) on top of the stack.
     *
     * @param code   list of generated instructions
     * @param c      address of the variable with the current character (first non-whitespace char)
     * @param result address of the variable for the value
     **/
    private static void readBool(List<Instruction<? extends Instruction.Par>> code, int c, int result) {
        Label tryFalse = Label.addLabel("read_bool_false");
        Label checkEnd = Label.addLabel("read_bool_check_end");
        Label error = Label.addLabel("read_bool_error");
        Label ok = Label.addLabel("read_bool_ok");

        // "true"
        code.add(new LitInstruction(1));
        code.add(new StoreInstruction(0, result));                  // result = 1
        jumpIfNotChar(code, c, 't', tryFalse);                      // doesn't start with 't' -> try "false"
        expectChars(code, c, "rue", error);                         // the rest must be "rue"
        code.add(new JumpInstruction(new AddressPar(checkEnd)));

        // "false"
        code.add(new LabelInstruction(tryFalse));
        code.add(new LitInstruction(0));
        code.add(new StoreInstruction(0, result));                  // result = 0
        jumpIfNotChar(code, c, 'f', error);                         // neither 't' nor 'f' -> error
        expectChars(code, c, "alse", error);                        // the rest must be "alse"

        // the word has to end right after it ("trueX" or "falsey" is not valid)
        code.add(new LabelInstruction(checkEnd));
        readChar(code, c);
        requireWordEnd(code, c, error);

        code.add(new LodInstruction(result));                       // valid, value on the stack
        code.add(new JumpInstruction(new AddressPar(ok)));

        // invalid input: print a message and stop the program
        errorAndHalt(code, error, "Error: read() expected true or false\n");

        code.add(new LabelInstruction(ok));
    }

    /**
     * Reads the given characters one by one, if any of them doesn't match, jumps to the error label.
     *
     * @param code     list of generated instructions
     * @param c        address of the variable with the current character
     * @param expected characters that have to follow on the input
     * @param error    label to jump to when a character doesn't match
     **/
    private static void expectChars(List<Instruction<? extends Instruction.Par>> code, int c, String expected,
                                    Label error) {
        for (char ch : expected.toCharArray()) {
            readChar(code, c);
            jumpIfNotChar(code, c, ch, error);
        }
    }

    /**
     * Jumps to the label if c is not the given character.
     *
     * @param code   list of generated instructions
     * @param c      address of the variable with the current character
     * @param ch     expected character
     * @param target label to jump to when c != ch
     **/
    private static void jumpIfNotChar(List<Instruction<? extends Instruction.Par>> code, int c, char ch,
                                      Label target) {
        code.add(new LodInstruction(c));
        code.add(new LitInstruction(ch));
        code.add(new OperationInstruction(OperationPar.OPS.EQU));   // c == ch ? 1 : 0
        code.add(new CondJumpInstruction(new AddressPar(target)));  // 0 -> jump
    }

    /**
     * Prints a string character by character.
     *
     * @param code list of generated instructions
     * @param text string to print
     **/
    private static void printText(List<Instruction<? extends Instruction.Par>> code, String text) {
        for (char ch : text.toCharArray()) {
            code.add(new LitInstruction(ch));
            code.add(new WriteInstruction());
        }
    }

    /**
     * Generates code for the read() built-in function.
     *
     * @param target       the read expression, its result type decides how the input is parsed
     * @param startAddress the starting address for temporary variables, the block must have
     *                     {@link #TEMP_VARS_COUNT} slots allocated from this address
     * @return a list of instructions that leave the read value on top of the stack
     **/
    public static List<Instruction<? extends Instruction.Par>> generateRead(IAstNodeExpression target,
                                                                            int startAddress) {

        List<Instruction<? extends Instruction.Par>> code = new ArrayList<>();

        // adresses for temporary values used
        int c = startAddress;          // last read character
        int result = startAddress + 1; // accumulated (integer part of the) value
        int neg = startAddress + 2;    // 1 if the number started with '-'
        int frac = startAddress + 3;   // fractional part of a real number (already scaled)
        int pow = startAddress + 4;    // weight of the current decimal digit

        readChar(code, c);
        skipWhitespace(code, c);

        switch (target.getExpressionResultType()) {
            case INT -> { // valid input: optional '-' and at least one digit, e.g. 42, -7
                Label error = Label.addLabel("read_int_error");
                Label ok = Label.addLabel("read_int_ok");

                readSign(code, c, neg); // read if It's negative or not
                requireDigit(code, c, error);       // "-", "abc" -> error
                readDigits(code, c, result);
                requireWordEnd(code, c, error);     // "12a", "3.5" -> error
                code.add(new LodInstruction(result));
                applySign(code, neg);
                code.add(new JumpInstruction(new AddressPar(ok)));

                errorAndHalt(code, error, "Error: read() expected int\n");
                code.add(new LabelInstruction(ok));
            }
            case REAL -> { // valid input: optional '-', digits and optionally '.' with digits, e.g. 3, 3.14, -0.5
                // reals are stored as integers multiplied by REAL_NUMBERS_SCALE
                int scale = Constants.REAL_NUMBERS_SCALE;
                Label error = Label.addLabel("read_real_error");
                Label ok = Label.addLabel("read_real_ok");

                readSign(code, c, neg);
                requireDigit(code, c, error);       // "-", ".5", "abc" -> error
                readDigits(code, c, result);
                readFraction(code, c, frac, pow, scale, error);
                requireWordEnd(code, c, error);     //this is so that something is after valid real throw error

                // value = result * scale + frac
                code.add(new LodInstruction(result));
                code.add(new LitInstruction(scale));
                code.add(new OperationInstruction(OperationPar.OPS.MUL));
                code.add(new LodInstruction(frac));
                code.add(new OperationInstruction(OperationPar.OPS.ADD));
                applySign(code, neg);
                code.add(new JumpInstruction(new AddressPar(ok)));

                errorAndHalt(code, error, "Error: read() expected real\n");
                code.add(new LabelInstruction(ok));
            }
            case BOOL -> readBool(code, c, result);

            default -> throw new IllegalArgumentException(
                    "Cannot read value of type " + target.getExpressionResultType());
        }

        return code;
    }

    /**
     * Reads one character from the input and stores it in c.
     *
     * @param code list of generated instructions
     * @param c    address of the variable for the character
     **/
    private static void readChar(List<Instruction<? extends Instruction.Par>> code, int c) {
        code.add(new ReadInstruction());       // REA, pushes the character code on the stack
        code.add(new StoreInstruction(0, c));
    }

    /**
     * Pushes 1 if c is a digit '0'..'9', else 0.
     *
     * @param code list of generated instructions
     * @param c    address of the variable with the character
     **/
    private static void isDigit(List<Instruction<? extends Instruction.Par>> code, int c) {
        code.add(new LodInstruction(c));
        code.add(new LitInstruction('0'));
        code.add(new OperationInstruction(OperationPar.OPS.MEQ));   // c >= '0'
        code.add(new LodInstruction(c));
        code.add(new LitInstruction('9' + 1));
        code.add(new OperationInstruction(OperationPar.OPS.LES));   // c < ':'
        code.add(new OperationInstruction(OperationPar.OPS.MUL));   // AND
    }

    /**
     * Skips whitespace: while (0 < c && c <= ' ') c = read char.
     * Stops on EOS too (if REA gives 0 or a negative value there), so it can't loop forever.
     *
     * @param code list of generated instructions
     * @param c    address of the variable with the current character
     **/
    private static void skipWhitespace(List<Instruction<? extends Instruction.Par>> code, int c) {
        Label loop = Label.addLabel("read_ws_loop");
        Label end = Label.addLabel("read_ws_end");

        code.add(new LabelInstruction(loop));
        code.add(new LitInstruction(0));
        code.add(new LodInstruction(c));
        code.add(new OperationInstruction(OperationPar.OPS.LES));   // 0 < c
        code.add(new LodInstruction(c));
        code.add(new LitInstruction(FIRST_NON_WS));
        code.add(new OperationInstruction(OperationPar.OPS.LES));   // c < '!'
        code.add(new OperationInstruction(OperationPar.OPS.MUL));   // AND
        code.add(new CondJumpInstruction(new AddressPar(end)));     // not whitespace -> done
        readChar(code, c);
        code.add(new JumpInstruction(new AddressPar(loop)));
        code.add(new LabelInstruction(end));
    }

    /**
     * If c is '-', sets neg to 1 and reads the next character, else sets neg to 0.
     *
     * @param code list of generated instructions
     * @param c    address of the variable with the current character
     * @param neg  address of the sign flag
     **/
    private static void readSign(List<Instruction<? extends Instruction.Par>> code, int c, int neg) {
        Label noSign = Label.addLabel("read_no_sign");

        code.add(new LitInstruction(0));
        code.add(new StoreInstruction(0, neg));                     // neg = 0

        code.add(new LodInstruction(c));
        code.add(new LitInstruction('-'));
        code.add(new OperationInstruction(OperationPar.OPS.EQU)); // if currently loaded char and - equal its negative
        // if its not equal jump out of the part that solves negative number
        code.add(new CondJumpInstruction(new AddressPar(noSign)));  // c != '-' -> skip
        code.add(new LitInstruction(1));
        code.add(new StoreInstruction(0, neg));                     // neg = 1
        readChar(code, c); // read next char in the input

        code.add(new LabelInstruction(noSign));
    }

    /**
     * Reads digits into result:
     * result = 0; while (isDigit(c)) { result = result * 10 + (c - '0'); c = read char; }
     *
     * @param code   list of generated instructions
     * @param c      address of the variable with the current character
     * @param result address of the variable for the number
     **/
    private static void readDigits(List<Instruction<? extends Instruction.Par>> code, int c, int result) {
        Label loop = Label.addLabel("read_digits_loop");
        Label end = Label.addLabel("read_digits_end");

        code.add(new LitInstruction(0));
        code.add(new StoreInstruction(0, result));

        code.add(new LabelInstruction(loop));
        isDigit(code, c);
        code.add(new CondJumpInstruction(new AddressPar(end)));     // not a digit -> done

        code.add(new LodInstruction(result));
        code.add(new LitInstruction(10));
        code.add(new OperationInstruction(OperationPar.OPS.MUL));   // result * 10
        code.add(new LodInstruction(c));
        code.add(new LitInstruction('0'));
        code.add(new OperationInstruction(OperationPar.OPS.SUB));   // c - '0'
        code.add(new OperationInstruction(OperationPar.OPS.ADD));
        code.add(new StoreInstruction(0, result));

        readChar(code, c);
        code.add(new JumpInstruction(new AddressPar(loop)));
        code.add(new LabelInstruction(end));
    }

    /**
     * Reads the fractional part of a real number, if c is '.'. Digits beyond the precision
     * of REAL_NUMBERS_SCALE are read but ignored (pow drops to 0).
     *
     * @param code  list of generated instructions
     * @param c     address of the variable with the current character
     * @param frac  address of the variable for the fractional part
     * @param pow   address of the variable for the current digit weight
     * @param scale REAL_NUMBERS_SCALE constant
     * @param error label to jump to when there is no digit after '.'
     **/
    private static void readFraction(List<Instruction<? extends Instruction.Par>> code, int c, int frac,
                                     int pow, int scale, Label error) {
        Label loop = Label.addLabel("read_frac_loop");
        Label end = Label.addLabel("read_frac_end");

        code.add(new LitInstruction(0));
        code.add(new StoreInstruction(0, frac));                    // frac = 0

        code.add(new LodInstruction(c));
        code.add(new LitInstruction('.'));
        code.add(new OperationInstruction(OperationPar.OPS.EQU));     // load current char and look if its .
        code.add(new CondJumpInstruction(new AddressPar(end)));     // no '.' -> no fractional part yet

        code.add(new LitInstruction(scale));
        code.add(new StoreInstruction(0, pow));                     // pow = scale
        readChar(code, c);   // read next char
        requireDigit(code, c, error); // "3." -> error, there has to be a digit after '.'

        // loop
        code.add(new LabelInstruction(loop));
        isDigit(code, c);
        code.add(new CondJumpInstruction(new AddressPar(end))); // jump to the end if it's not digit

        code.add(new LodInstruction(pow));
        code.add(new LitInstruction(10));
        code.add(new OperationInstruction(OperationPar.OPS.DIV));
        code.add(new StoreInstruction(0, pow));                     // pow = pow / 10

        code.add(new LodInstruction(frac));
        code.add(new LodInstruction(pow));
        code.add(new LodInstruction(c));
        code.add(new LitInstruction('0'));
        code.add(new OperationInstruction(OperationPar.OPS.SUB));
        code.add(new OperationInstruction(OperationPar.OPS.MUL));   // pow * (c - '0')
        code.add(new OperationInstruction(OperationPar.OPS.ADD));
        code.add(new StoreInstruction(0, frac));                    // frac += pow * digit

        readChar(code, c);
        code.add(new JumpInstruction(new AddressPar(loop)));
        code.add(new LabelInstruction(end));
    }

    /**
     * Negates the value on top of the stack if neg is set.
     *
     * @param code list of generated instructions
     * @param neg  address of the sign flag
     **/
    private static void applySign(List<Instruction<? extends Instruction.Par>> code, int neg) {
        Label end = Label.addLabel("read_sign_end");

        code.add(new LodInstruction(neg));
        code.add(new CondJumpInstruction(new AddressPar(end)));     // neg == 0 -> keep the value
        code.add(new OperationInstruction(OperationPar.OPS.UMIN));
        code.add(new LabelInstruction(end));
    }
}