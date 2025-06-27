package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for discarding the currently selected component.
 *
 * This class handles requests to throw away the selected component. The discard process
 * is delegated to the ServerManager which manages the player's inventory and component pool.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ThrowComponentRequest extends ClientRequest{

    /**
     * Constructs a new ThrowComponentRequest for the specified player.
     *
     * @param nickname the nickname of the player making the request
     */
    public ThrowComponentRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the throw component request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the component discard
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.throwComponent(nickname);
    }
}
