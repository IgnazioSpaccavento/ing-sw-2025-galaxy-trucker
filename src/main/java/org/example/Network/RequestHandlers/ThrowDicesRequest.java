package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for rolling dice to determine an outcome.
 *
 * This class handles requests to throw dice for the player. The dice rolling process
 * is delegated to the ServerManager which manages the game logic for random events.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ThrowDicesRequest extends ClientRequest{

    /**
     * Constructs a new ThrowDicesRequest for the specified player.
     *
     * @param nickname the nickname of the player making the request
     */
    public ThrowDicesRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the throw dices request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the dice rolling
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.throwDices(nickname);
    }
}
