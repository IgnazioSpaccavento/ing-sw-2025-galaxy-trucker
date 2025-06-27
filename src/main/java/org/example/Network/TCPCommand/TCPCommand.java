package org.example.Network.TCPCommand;

/**
 * Abstract base class for TCP commands used in the Galaxy Trucker network communication.
 *
 * This class provides a common structure for all TCP commands, including a command identifier
 * and a serialization method that subclasses must implement. It serves as the foundation
 * for the command pattern implementation in the TCP communication layer.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public abstract class TCPCommand {
    /** The command identifier string */
    protected final String command;

    /**
     * Constructs a new TCP command with the specified command identifier.
     *
     * @param command the command identifier string
     */
    protected TCPCommand(String command) {
        this.command = command;
    }

    /**
     * Returns the command identifier.
     *
     * @return the command identifier string
     */
    public String getCommand() {return command;}
    
    /**
     * Serializes the command to a string representation for network transmission.
     *
     * @return the serialized command string
     */
    public abstract String serialize();
}
