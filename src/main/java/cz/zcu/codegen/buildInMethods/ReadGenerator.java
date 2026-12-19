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

    /**
     * Private constructor to prevent instantiation of this utility class.
     **/
    private ReadGenerator() {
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
            case INT -> {
                readSign(code, c, neg); // read if It's negative or not
                readDigits(code, c, result);
                code.add(new LodInstruction(result));
                applySign(code, neg);
            }
            case REAL -> { // reals are stored as integers multiplied by REAL_NUMBERS_SCALE
                int scale = Constants.REAL_NUMBERS_SCALE;

                readSign(code, c, neg);
                readDigits(code, c, result);
                readFraction(code, c, frac, pow, scale);

                // value = result * scale + frac
                code.add(new LodInstruction(result));
                code.add(new LitInstruction(scale));
                code.add(new OperationInstruction(OperationPar.OPS.MUL));
                code.add(new LodInstruction(frac));
                code.add(new OperationInstruction(OperationPar.OPS.ADD));
                applySign(code, neg);
            }
            case BOOL -> { // a word starting with 't' (true) or '1' is true, anything else is false
                code.add(new LodInstruction(c));
                code.add(new LitInstruction('t'));
                code.add(new OperationInstruction(OperationPar.OPS.EQU));
                code.add(new LodInstruction(c));
                code.add(new LitInstruction('1'));
                code.add(new OperationInstruction(OperationPar.OPS.EQU));
                code.add(new OperationInstruction(OperationPar.OPS.ADD)); // at most one of them is 1
                code.add(new StoreInstruction(0, result));
                skipWord(code, c); // consume the rest of the word (e.g. "rue" from "true")
                code.add(new LodInstruction(result));
            }

            // TO-DO reading of strings and arrays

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
     * Stops on EOF too (if REA gives 0 or a negative value there), so it can't loop forever.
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
     * Skips the rest of a word: while (c > ' ') c = read char.
     *
     * @param code list of generated instructions
     * @param c    address of the variable with the current character
     **/
    private static void skipWord(List<Instruction<? extends Instruction.Par>> code, int c) {
        Label loop = Label.addLabel("read_word_loop");
        Label end = Label.addLabel("read_word_end");

        code.add(new LabelInstruction(loop));
        code.add(new LitInstruction(' '));
        code.add(new LodInstruction(c));
        code.add(new OperationInstruction(OperationPar.OPS.LES));   // ' ' < c
        code.add(new CondJumpInstruction(new AddressPar(end)));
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
     **/
    private static void readFraction(List<Instruction<? extends Instruction.Par>> code, int c, int frac,
                                     int pow, int scale) {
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