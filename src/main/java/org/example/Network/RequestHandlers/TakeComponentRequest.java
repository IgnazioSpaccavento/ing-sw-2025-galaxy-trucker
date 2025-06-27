package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for taking a component from the available component pool.
 *
 * This class handles requests to select a component from the shared pool. The selection process
 * is delegated to the ServerManager which manages the component pool and player inventory.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class TakeComponentRequest extends ClientRequest{
    /**
     * Constructs a new TakeComponentRequest for the specified player.
     *
     * @param nickname the nickname of the player making the request
     */
    public TakeComponentRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the take component request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the component selection
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.takeComponent(nickname);
    }
}
