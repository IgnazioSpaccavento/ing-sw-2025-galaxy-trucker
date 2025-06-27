package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for adding cargo to cargo hold components on a player's ship.
 * 
 * This class handles requests to add cargo of a specific color to cargo hold components
 * at given coordinates on the player's ship. The operation is delegated to the ServerManager
 * which validates the component type and performs the cargo addition.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class AddCargoRequest extends ClientRequest{
    /** The color of the cargo to add */
    String color;
    /** The x-coordinate of the cargo hold component */
    int x;
    /** The y-coordinate of the cargo hold component */
    int y;

    /**
     * Constructs a new AddCargoRequest for the specified player, cargo color, and coordinates.
     * 
     * @param nickname the nickname of the player making the request
     * @param color the color of the cargo to add
     * @param x the x-coordinate of the cargo hold component
     * @param y the y-coordinate of the cargo hold component
     */
    public AddCargoRequest(String nickname, String color, int x, int y) {
        super(nickname);
        this.color = color;
        this.x = x;
        this.y = y;
    }

    /**
     * Handles the add cargo request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the cargo addition
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.addCargo(nickname, color, x, y);
    }
}
