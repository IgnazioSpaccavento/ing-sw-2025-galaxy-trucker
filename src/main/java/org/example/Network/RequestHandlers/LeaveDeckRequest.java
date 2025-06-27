package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for leaving the deck view mode.
 * 
 * This class handles requests to exit the deck viewing mode and return
 * to the normal game view. The leaving process is delegated to the ServerManager
 * which manages the deck view state transitions.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class LeaveDeckRequest extends ClientRequest{
    /**
     * Constructs a new LeaveDeckRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public LeaveDeckRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the leave deck request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the deck leaving
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.leaveDeck(nickname);
    }
} 