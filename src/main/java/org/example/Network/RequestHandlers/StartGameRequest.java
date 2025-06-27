package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for starting the game session.
 *
 * This class handles requests to start the game for all connected players. The start process
 * is delegated to the ServerManager which validates the game state and initiates the game.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class StartGameRequest extends ClientRequest{
    /**
     * Constructs a new StartGameRequest for the specified player.
     *
     * @param nickname the nickname of the player making the request
     */
    public StartGameRequest(String nickname) {super(nickname);}

    /**
     * Handles the start game request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the game start
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {server.startGame(nickname);}
}
