package org.example.Network.TCPCommand;

/**
 * TCP command indicating the start of the active games list.
 *
 * This command is sent to notify clients that a list of active games
 * is about to be transmitted, allowing them to prepare to receive
 * the game information.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ActiveGamesStart extends TCPCommand{
    /**
     * Constructs a new ActiveGamesStart command.
     */
    public ActiveGamesStart(){
        super("ACTIVE_GAMES_START");
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string "ACTIVE_GAMES_START"
     */
    @Override
    public String serialize(){
        return "ACTIVE_GAMES_START";
    }
}
