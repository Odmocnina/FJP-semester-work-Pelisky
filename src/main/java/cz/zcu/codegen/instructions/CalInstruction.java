package cz.zcu.codegen.instructions;

public final class CalInstruction extends Instruction {

    /**
     * Constructor for the CAL instruction with level 0
     * (procedures are declared only in the global scope, so level 0 is enough)
     *
     * @param par label of the called procedure/function
     **/
    public CalInstruction(Instruction.Par par) {
        this(0, par);
    }

    /**
     * Constructor for the CAL instruction with explicit level
     *
     * @param level level difference between the caller and the declaration of the called procedure
     * @param par label of the called procedure/function
     **/
    public CalInstruction(int level, Instruction.Par par) {
        super("CAL", level, par);
    }

}
