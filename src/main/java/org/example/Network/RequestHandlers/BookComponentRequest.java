package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for booking components from the available component pool.
 * 
 * This class handles requests to reserve components for players from the shared
 * component pool. The booking operation is delegated to the ServerManager which
 * manages the component availability and player reservations.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class BookComponentRequest extends ClientRequest{
    /**
     * Constructs a new BookComponentRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public BookComponentRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the book component request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the component booking
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.bookComponent(nickname);
    }
}
