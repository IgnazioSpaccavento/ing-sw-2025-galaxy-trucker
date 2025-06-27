package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for removing cargo from cargo hold components on a player's ship.
 *
 * This class handles requests to remove cargo of a specific color from cargo hold components
 * at given coordinates on the player's ship. The removal process is delegated to the ServerManager
 * which validates the component type and performs the cargo removal.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class RemoveCargoRequest extends ClientRequest{
    /** The color of the cargo to remove */
    String color;
    /** The x-coordinate of the cargo hold component */
    int x;
    /** The y-coordinate of the cargo hold component */
    int y;

    /**
     * Constructs a new RemoveCargoRequest for the specified player, cargo color, and coordinates.
     *
     * @param nickname the nickname of the player making the request
     * @param color the color of the cargo to remove
     * @param x the x-coordinate of the cargo hold component
     * @param y the y-coordinate of the cargo hold component
     */
    public RemoveCargoRequest(String nickname, String color, int x, int y) {
        super(nickname);
        this.color = color;
        this.x = x;
        this.y = y;
    }

    /**
     * Handles the remove cargo request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the cargo removal
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.removeCargo(nickname, color, x, y);
    }
}
