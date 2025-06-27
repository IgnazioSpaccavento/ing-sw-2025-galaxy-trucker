package org.example.Network.TCPCommand;

/**
 * TCP command for sending informational messages to clients.
 *
 * This command is used to send general information, notifications, or status updates
 * to connected clients during the game.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class InfoMessage extends TCPCommand {
    /** The informational message content */
    private final String infoMessage;

    /**
     * Constructs a new InfoMessage with the specified message content.
     *
     * @param infoMessage the informational message to send
     */
    public InfoMessage(String infoMessage) {
        super("NOTIFICATION");
        this.infoMessage = infoMessage;
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string in format "NOTIFICATION message"
     */
    @Override
    public String serialize() {
        return "NOTIFICATION " + infoMessage;
    }
}