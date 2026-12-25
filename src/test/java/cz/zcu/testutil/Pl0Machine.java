package cz.zcu.testutil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/********************************************
 * Very small PL/0 interpreter used only by the tests, so the generated code can be run and its output checked.
 * Behaves like the online simulator: the program ends with RET in the main frame (base 0),
 * REA with an empty input is an error, labels (lines starting with '@') are resolved to addresses.
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ********************************************/
public final class Pl0Machine {

    /** maximum number of executed instructions, so an endless loop doesn't block the tests **/
    private static final int MAX_STEPS = 1_000_000;

    /** one instruction of the program **/
    private record Ins(String op, int level, int par) {
    }

    private Pl0Machine() {
    }

    /**
     * Runs the PL/0 code produced by the CodeGenerator.
     *
     * @param code  generated code, one instruction per line
     * @param input characters available for REA
     * @return everything printed by WRI
     **/
    public static String run(String code, String input) {
        List<Ins> program = parse(code);
        int[] s = new int[10_000];
        int t = -1;
        int b = 0;
        int p = 0;
        int inputPos = 0;
        StringBuilder out = new StringBuilder();

        for (int steps = 0; steps < MAX_STEPS; steps++) {
            if (p < 0 || p >= program.size()) {
                throw new IllegalStateException("PC out of program: " + p + ", output so far: " + tail(out));
            }
            Ins ins = program.get(p++);
            switch (ins.op) {
                case "LIT" -> s[++t] = ins.par;
                case "LOD" -> {
                    int v = s[base(s, b, ins.level) + ins.par];
                    s[++t] = v;
                }
                case "STO" -> s[base(s, b, ins.level) + ins.par] = s[t--];
                case "INT" -> t += ins.par;
                case "JMP" -> p = ins.par;
                case "JMC" -> {
                    if (s[t--] == 0) {
                        p = ins.par;
                    }
                }
                case "CAL" -> {
                    s[t + 1] = base(s, b, ins.level);
                    s[t + 2] = b;
                    s[t + 3] = p;
                    b = t + 1;
                    p = ins.par;
                }
                case "RET" -> {
                    if (b == 0) {
                        return out.toString();
                    }
                    t = b - 1;
                    p = s[t + 3];
                    b = s[t + 2];
                }
                case "REA" -> {
                    if (inputPos >= input.length()) {
                        throw new IllegalStateException("Nothing to read from the input");
                    }
                    s[++t] = input.charAt(inputPos++);
                }
                case "WRI" -> out.append((char) s[t--]);
                case "PLD" -> {
                    int address = s[t--];
                    int level = s[t];
                    s[t] = s[base(s, b, level) + address];
                }
                case "OPR" -> t = operation(s, t, ins.par);
                default -> throw new IllegalStateException("Unknown instruction " + ins.op);
            }
        }
        throw new IllegalStateException("Program did not end in " + MAX_STEPS + " steps, output so far: " + tail(out));
    }

    /** last part of the output, so an endless loop doesn't produce a huge error message **/
    private static String tail(StringBuilder out) {
        return out.length() <= 200 ? out.toString() : "..." + out.substring(out.length() - 200);
    }

    private static int operation(int[] s, int t, int op) {
        if (op == 1) {          // UMIN
            s[t] = -s[t];
            return t;
        }
        int y = s[t--];
        int x = s[t];
        s[t] = switch (op) {
            case 2 -> x + y;
            case 3 -> x - y;
            case 4 -> x * y;
            case 5 -> x / y;
            case 6 -> x % y;
            case 8 -> x == y ? 1 : 0;
            case 9 -> x != y ? 1 : 0;
            case 10 -> x < y ? 1 : 0;
            case 11 -> x >= y ? 1 : 0;
            case 12 -> x > y ? 1 : 0;
            case 13 -> x <= y ? 1 : 0;
            default -> throw new IllegalStateException("Unknown operation " + op);
        };
        return t;
    }

    private static int base(int[] s, int b, int level) {
        int result = b;
        for (int i = 0; i < level; i++) {
            result = s[result];
        }
        return result;
    }

    private static List<Ins> parse(String code) {
        Map<String, Integer> labels = new HashMap<>();
        List<String[]> lines = new ArrayList<>();
        for (String line : code.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("@")) {
                labels.put(line, lines.size());
            } else {
                lines.add(line.split("\\s+"));
            }
        }
        List<Ins> program = new ArrayList<>();
        for (String[] parts : lines) {
            String par = parts[2];
            int value = par.startsWith("@") ? resolve(labels, par) : Integer.parseInt(par);
            program.add(new Ins(parts[0], Integer.parseInt(parts[1]), value));
        }
        return program;
    }

    private static int resolve(Map<String, Integer> labels, String label) {
        Integer address = labels.get(label);
        if (address == null) {
            throw new IllegalStateException("Unknown label " + label);
        }
        return address;
    }
}
