package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for removing components from a player's ship.
 *
 * This class handles requests to remove components at specific coordinates on the player's ship.
 * The removal process is delegated to the ServerManager which validates the component type and
 * performs the removal.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class RemoveComponentRequest extends ClientRequest{
    /** The x-coordinate of the component to remove */
    int x;
    /** The y-coordinate of the component to remove */
    int y;

    /**
     * Constructs a new RemoveComponentRequest for the specified player and coordinates.
     *
     * @param nickname the nickname of the player making the request
     * @param x the x-coordinate of the component to remove
     * @param y the y-coordinate of the component to remove
     */
    public RemoveComponentRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    /**
     * Handles the remove component request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the component removal
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.removeComponent(nickname, x, y);
    }
}
