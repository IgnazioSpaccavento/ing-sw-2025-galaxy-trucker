package org.example.Network.TCPCommand;

/**
 * TCP command indicating that a mode selection is required.
 *
 * This command is sent to notify clients that they need to select a game mode
 * (e.g., join existing game or create new game).
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ModeSelection extends TCPCommand{
    /**
     * Constructs a new ModeSelection command.
     */
    public ModeSelection() {
        super("MODE_SELECTION");
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string "MODE_SELECTION"
     */
    @Override
    public String serialize() {
        return "MODE_SELECTION";
    }
}
