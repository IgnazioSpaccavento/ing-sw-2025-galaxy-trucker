package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for leaving the current component selection.
 * 
 * This class handles requests to cancel the current component selection and
 * return to the previous state. The leaving process is delegated to the ServerManager
 * which manages the component selection state.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class LeaveComponentRequest extends ClientRequest{
    /**
     * Constructs a new LeaveComponentRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public LeaveComponentRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the leave component request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the component leaving
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.leaveComponent(nickname);
    }
}
