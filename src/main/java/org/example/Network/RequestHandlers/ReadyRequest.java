package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for marking a player as ready for the current game phase.
 * 
 * This class handles requests to set a player's ready status, indicating they
 * have completed their current actions and are prepared to proceed. The ready
 * process is delegated to the ServerManager which manages player readiness states.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ReadyRequest extends ClientRequest{
    /**
     * Constructs a new ReadyRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public ReadyRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the ready request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the ready status
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {server.ready(nickname);}
}
