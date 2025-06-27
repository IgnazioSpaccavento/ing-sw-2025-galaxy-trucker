package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for choosing double engine components on a player's ship.
 * 
 * This class handles requests to select double engine components at specific coordinates
 * on the player's ship. The selection process is delegated to the ServerManager
 * which validates the component type and performs the selection.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ChooseDoubleEngineRequest extends ClientRequest{
    /** The x-coordinate of the double engine component to choose */
    int x;
    /** The y-coordinate of the double engine component to choose */
    int y;
    
    /**
     * Constructs a new ChooseDoubleEngineRequest for the specified player and coordinates.
     * 
     * @param nickname the nickname of the player making the request
     * @param x the x-coordinate of the double engine component to choose
     * @param y the y-coordinate of the double engine component to choose
     */
    public ChooseDoubleEngineRequest(String nickname, int x, int y){
        super(nickname);
        this.x = x;
        this.y = y;
    }

    /**
     * Handles the choose double engine request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the double engine selection
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.chooseDoubleEngine(nickname, x, y);
    }
}
