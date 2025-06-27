package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for finishing ship construction and determining race position.
 * 
 * This class handles requests to complete ship building and place the player
 * at a specific position in the race. The finishing process is delegated to
 * the ServerManager which manages the ship completion and race positioning.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class FinishShipRequest extends ClientRequest {
    /** The position in the race where the player finishes */
    int position;

    /**
     * Constructs a new FinishShipRequest for the specified player and race position.
     * 
     * @param nickname the nickname of the player making the request
     * @param position the position in the race where the player finishes
     */
    public FinishShipRequest(String nickname, int position) {
        super(nickname);
        this.position = position;
    }

    /**
     * Handles the finish ship request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the ship finishing
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.finishShip(nickname, position);
    }
}
