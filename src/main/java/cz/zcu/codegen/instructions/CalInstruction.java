package cz.zcu.codegen.instructions;

/******************************************
 * Class for representing CAL (allocation of calling a method) instruction
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public final class CalInstruction extends Instruction<AddressPar> {

    /**
     * Constructor for the CAL instruction with level 0
     * (procedures are declared only in the global scope, so level 0 is enough)
     *
     * @param par label of the called procedure/function
     **/
    public CalInstruction(AddressPar par) {
        this(0, par);
    }

    /**
     * Constructor for the CAL instruction with explicit level
     *
     * @param level level difference between the caller and the declaration of the called procedure
     * @param par label of the called procedure/function
     **/
    public CalInstruction(int level, AddressPar par) {
        super("CAL", level, par);
    }

}
