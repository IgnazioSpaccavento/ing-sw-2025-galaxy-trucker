package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for placing components on a player's ship.
 * 
 * This class handles requests to place the currently selected component on the ship
 * at specified row and column coordinates. The placement process is delegated to
 * the ServerManager which validates the placement and updates the ship structure.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class PutComponentRequest extends ClientRequest{
    /** The row coordinate where to place the component */
    int row;
    /** The column coordinate where to place the component */
    int col;
    
    /**
     * Constructs a new PutComponentRequest for the specified player and coordinates.
     * 
     * @param nickname the nickname of the player making the request
     * @param row the row coordinate where to place the component
     * @param col the column coordinate where to place the component
     */
    public PutComponentRequest(String nickname, int row, int col){
        super(nickname);
        this.row = row;
        this.col = col;
    }

    /**
     * Handles the put component request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the component placement
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.putComponent(nickname, row, col);
    }
}
