package cz.zcu.ast.nodes;

/******************************************
 * Record class representing parameter of fuctions/procedures
 *
 * @param name name of the parameter
 * @param type type ofg the parameter
 *****************************************/
public record Parameter(String name, String type) {

    /**
     * to String method giving string representation of the Parameter node
     *
     * @return string representation of the parameter
     **/
    @Override
    public String toString() { return name + ": " + type; }
}
