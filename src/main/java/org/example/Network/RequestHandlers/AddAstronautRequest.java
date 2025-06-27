package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for adding astronauts to cabin components on a player's ship.
 * 
 * This class handles requests to add astronauts to cabin components at specific coordinates
 * on the player's ship. The operation is delegated to the ServerManager which validates
 * the component type and performs the astronaut addition.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class AddAstronautRequest extends ClientRequest{
    /** The x-coordinate of the cabin component */
    int x;
    /** The y-coordinate of the cabin component */
    int y;

    /**
     * Constructs a new AddAstronautRequest for the specified player and coordinates.
     * 
     * @param nickname the nickname of the player making the request
     * @param x the x-coordinate of the cabin component
     * @param y the y-coordinate of the cabin component
     */
    public AddAstronautRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    /**
     * Handles the add astronaut request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the astronaut addition
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.addAstronaut(nickname, x, y);
    }
}
