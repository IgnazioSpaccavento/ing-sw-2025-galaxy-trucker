package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for taking a previously booked component by its index.
 *
 * This class handles requests to retrieve a booked component at the specified index.
 * The retrieval process is delegated to the ServerManager which manages the booked components.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class TakeBookedComponentRequest extends ClientRequest{
    /** The index of the booked component to take */
    int index;
    /**
     * Constructs a new TakeBookedComponentRequest for the specified player and component index.
     *
     * @param nickname the nickname of the player making the request
     * @param index the index of the booked component to take
     */
    public TakeBookedComponentRequest(String nickname, int index) {
        super(nickname);
        this.index = index;
    }

    /**
     * Handles the take booked component request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the booked component retrieval
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.takeBookedComponent(nickname, index);
    }
}
