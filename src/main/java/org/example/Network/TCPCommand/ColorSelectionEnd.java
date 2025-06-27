package org.example.Network.TCPCommand;

/**
 * TCP command indicating the end of the color selection phase.
 *
 * This command is sent to notify clients that the color selection process has been completed
 * and the game can proceed to the next phase.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ColorSelectionEnd extends TCPCommand{
    /**
     * Constructs a new ColorSelectionEnd command.
     */
    public ColorSelectionEnd(){
        super("COLOR_SELECTION_END");
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string "COLOR_SELECTION_END"
     */
    @Override
    public String serialize() {
        return "COLOR_SELECTION_END";
    }
}
