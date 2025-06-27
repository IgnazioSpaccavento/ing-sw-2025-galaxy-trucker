package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for hiding enemy ship view and returning to normal view mode.
 * 
 * This class handles requests to exit the enemy ship viewing mode and return
 * to the normal game view. The hiding process is delegated to the ServerManager
 * which manages the view state transitions.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class HideEnemyShipRequest extends ClientRequest {
    /**
     * Constructs a new HideEnemyShipRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public HideEnemyShipRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the hide enemy ship request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the view hiding
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.hideEnemyShip(nickname);
    }
} 