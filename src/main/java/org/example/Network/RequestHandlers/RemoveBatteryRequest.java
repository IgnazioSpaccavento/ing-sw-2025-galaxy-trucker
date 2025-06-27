package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for removing battery components from a player's ship.
 * 
 * This class handles requests to remove battery components at specific coordinates
 * on the player's ship. The removal process is delegated to the ServerManager
 * which validates the component type and performs the battery removal.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class RemoveBatteryRequest extends ClientRequest{
    /** The x-coordinate of the battery component */
    int x;
    /** The y-coordinate of the battery component */
    int y;

    /**
     * Constructs a new RemoveBatteryRequest for the specified player and coordinates.
     * 
     * @param nickname the nickname of the player making the request
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     */
    public RemoveBatteryRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    /**
     * Handles the remove battery request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the battery removal
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.removeBattery(nickname, x, y);
    }
}
