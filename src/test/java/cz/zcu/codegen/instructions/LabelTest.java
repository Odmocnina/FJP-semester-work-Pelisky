package cz.zcu.codegen.instructions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/********************************************
 * Tests of unique labels.
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 ********************************************/
class LabelTest {

    @Test
    void sameNameGivesDifferentLabels() {
        var first = Label.addLabel("dup");
        var second = Label.addLabel("dup");
        assertNotEquals(first.getName(), second.getName());
        assertTrue(second.getName().startsWith("dup"));
    }

    @Test
    void addressParameterPrintsLabel() {
        var label = Label.addLabel("print");
        assertEquals("@" + label.getName(), new AddressPar(label).getString());
    }

}
