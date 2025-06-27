package org.example.Network.TCPCommand;

/**
 * TCP command indicating that a game selection is required.
 *
 * This command is sent to notify clients that they need to select a game to join
 * from the list of available games.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class SelectGame extends TCPCommand{
    /**
     * Constructs a new SelectGame command.
     */
    public SelectGame(){
        super("SELECT_GAME");
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string "SELECT_GAME"
     */
    @Override
    public String serialize() {
        return "SELECT_GAME";
    }
}
