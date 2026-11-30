package cz.zcu.codegen.instructions;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/*******************************************
 * Abstract class for representing Label
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 *******************************************/
public class Label {

	/** name of the label **/
	private final String name;

	/**
	 * Constructor of the label
	 *
	 * @param name name of the label
	 **/
	Label(String name) {
		this.name = name;
	}

	/**
	 * Gets the name of the label
	 *
	 * @return string with name of the label
	 **/
	public String getName() {
		return name;
	}

	/** All labels defined in program **/
	private static final Set<String> LABELS = new HashSet<>();

	/**
	 * Creates a label with the given name as base.
	 * !Mangles names if a label exists! Do not use the string given as argument to refer to the label!
	 * Use only the returned {@code Label} object.
	 *
	 * @param name Requested name of the new {@code Label}. May be mangled if duplicate.
	 * @return Actual {@code Label}
	 **/
	public static Label addLabel(String name) {
		if (LABELS.contains(name)) {
			var r = new Random();
			String newname = name + r.nextInt();
			while (LABELS.contains(newname)) {
				newname = name + r.nextInt();
			}
			LABELS.add(newname);
			return new Label(newname);
		} else {
			LABELS.add(name);
			return new Label(name);
		}
	}
}
