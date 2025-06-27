package org.example.Network.TCPCommand;

/**
 * TCP command indicating the start of the color selection phase.
 *
 * This command is sent to notify clients that the color selection process is beginning
 * and they should prepare to choose their player colors.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ColorSelectionStart extends TCPCommand {
    /**
     * Constructs a new ColorSelectionStart command.
     */
    public ColorSelectionStart() {
        super("COLOR_SELECTION_START");
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string "COLOR_SELECTION_START"
     */
    @Override
    public String serialize() {
        return "COLOR_SELECTION_START";
    }
}
