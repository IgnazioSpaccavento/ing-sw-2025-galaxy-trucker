package org.example.Network.TCPCommand;

/**
 * TCP command for sending error messages to clients.
 *
 * This command is used to send error notifications or failure messages
 * to connected clients when something goes wrong during the game.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ErrorMessage extends TCPCommand{
    /** The error message content */
    private final String errorMessage;

    /**
     * Constructs a new ErrorMessage with the specified error content.
     *
     * @param errorMessage the error message to send
     */
    public ErrorMessage(String errorMessage) {
        super("ERROR");
        this.errorMessage = errorMessage;
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string in format "ERROR message"
     */
    @Override
    public String serialize() {
        return "ERROR" + errorMessage;
    }
}
