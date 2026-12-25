package cz.zcu.codegen.instructions;

/******************************************
 * Class for representing REA (read from input) instruction
 *
 * @author Michael Hladky, Viktor Verner
 * @version 1.0
 ******************************************/
public final class ReadInstruction extends Instruction<NumeralPar> {

    /**
     * Constructor for read instruction
     **/
    public ReadInstruction() {
        super("REA", 0, new NumeralPar(0));
    }
}
