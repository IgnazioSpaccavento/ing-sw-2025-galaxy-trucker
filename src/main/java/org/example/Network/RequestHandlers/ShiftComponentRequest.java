package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for rotating a component on a player's ship.
 *
 * This class handles requests to rotate the currently selected component clockwise by 90 degrees.
 * The rotation process is delegated to the ServerManager which manages the component orientation.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ShiftComponentRequest extends ClientRequest{
    /**
     * Constructs a new ShiftComponentRequest for the specified player.
     *
     * @param nickname the nickname of the player making the request
     */
    public ShiftComponentRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the shift component request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the component rotation
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.shiftComponent(nickname);
    }
}
