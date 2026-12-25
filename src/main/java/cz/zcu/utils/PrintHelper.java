package cz.zcu.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**************************************
 * Class with static methods for printing messages
 *
 * @author Michael Hladky, Victor Verner
 * @version 1.0
 **************************************/
public class PrintHelper {

    /** logger used for logging **/
    private static final Logger logger = LogManager.getLogger();

    /**
     * Method used for printing error message when no argument is given
     **/
    public static void noArguments() {
        logger.fatal("No arguments were given for the program!");
        logger.fatal("Give the name of the .pel source file after the --file argument");
    }

    /**
     * Method for printing error message when argument .pel file was not found
     **/
    public static void fileNotExists() {
        logger.fatal("Given .pel file was not found!");
    }

    /**
     * Method for printing error message when there is no .pel file in the arguments
     **/
    public static void noPelFileGiven() {
        logger.fatal("No .pel file given in the arguments!");
    }

    /**
     * Method for printing an Easter egg
     **/
    public static void easterEgg() {
        System.out.print("https://en.wikipedia.org/wiki/Cosy_Dens");
    }

}
