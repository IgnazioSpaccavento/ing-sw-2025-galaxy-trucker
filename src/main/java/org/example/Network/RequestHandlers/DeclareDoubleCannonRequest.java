package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for declaring double cannon components on a player's ship.
 * 
 * This class handles requests to declare double cannon components at specific coordinates
 * on the player's ship. The declaration process is delegated to the ServerManager
 * which validates the component type and performs the declaration.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class DeclareDoubleCannonRequest extends ClientRequest{
    /** The x-coordinate of the double cannon component to declare */
    int x;
    /** The y-coordinate of the double cannon component to declare */
    int y;

    /**
     * Constructs a new DeclareDoubleCannonRequest for the specified player and coordinates.
     * 
     * @param nickname the nickname of the player making the request
     * @param x the x-coordinate of the double cannon component to declare
     * @param y the y-coordinate of the double cannon component to declare
     */
    public DeclareDoubleCannonRequest(String nickname, int x ,int y){
        super(nickname);
        this.x = x;
        this.y = y;
    }
    
    /**
     * Handles the declare double cannon request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the double cannon declaration
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.declareDoubleCannon(nickname, x, y);
    }
}
