package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for passing the current turn or action.
 * 
 * This class handles requests to skip the current action or turn for a player.
 * The pass process is delegated to the ServerManager which manages the turn
 * progression and action skipping.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class PassRequest extends ClientRequest{

    /**
     * Constructs a new PassRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public PassRequest(String nickname){
        super(nickname);
    }

    /**
     * Handles the pass request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the pass action
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.pass(nickname);
    }
}
