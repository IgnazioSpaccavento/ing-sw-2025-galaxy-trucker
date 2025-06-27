package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for taking an uncovered component by its index.
 *
 * This class handles requests to select an uncovered component at the specified index.
 * The selection process is delegated to the ServerManager which manages the uncovered components.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class TakeUncoveredComponent extends ClientRequest{
    /** The index of the uncovered component to take */
    int index;
    /**
     * Constructs a new TakeUncoveredComponent for the specified player and component index.
     *
     * @param nickname the nickname of the player making the request
     * @param index the index of the uncovered component to take
     */
    public TakeUncoveredComponent(String nickname, int index) {
        super(nickname);
        this.index = index;
    }

    /**
     * Handles the take uncovered component request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the uncovered component selection
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.takeUncoveredComponent(nickname, index);
    }
}
