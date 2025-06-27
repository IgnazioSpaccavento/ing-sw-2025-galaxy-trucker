package org.example.Network.TCPCommand;

/**
 * TCP command indicating that a game name input is required.
 *
 * This command is sent to notify clients that they need to provide a name
 * for a new game they want to create.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class GameNameCommand extends TCPCommand{
    /**
     * Constructs a new GameNameCommand.
     */
    public GameNameCommand() {
        super("GAME_NAME");
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string "GAME_NAME"
     */
    @Override
    public String serialize() {
        return "GAME_NAME";
    }
}
