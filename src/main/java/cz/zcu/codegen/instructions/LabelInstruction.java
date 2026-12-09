package cz.zcu.codegen.instructions;

/******************************************
 * Class for representing label instruction
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ******************************************/
public final class LabelInstruction extends Instruction<AddressPar> {

	/**
	 * Constructor for the label instruction
	 *
	 * @param labelname name of the label
	 **/
	public LabelInstruction(String labelname) {
		super("", 0, new AddressPar(Label.addLabel(labelname)));
	}

	/**
	 * Constructor for the label instruction
	 *
	 * @param label label to be used
	 **/
	public LabelInstruction(Label label) {
		super("", 0, new AddressPar(label));
	}
}
