package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for choosing ship parts during game actions.
 * 
 * This class handles requests to select specific parts of a player's ship for
 * various game actions. The selection process is delegated to the ServerManager
 * which processes the ship part choice.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ChoosePartShipRequest extends ClientRequest{
    /** The index of the ship part to choose */
    int choice;
    
    /**
     * Constructs a new ChoosePartShipRequest for the specified player and ship part choice.
     * 
     * @param nickname the nickname of the player making the request
     * @param choice the index of the ship part to choose
     */
    public ChoosePartShipRequest(String nickname, int choice){
        super(nickname);
        this.choice = choice;
    }
    
    /**
     * Handles the choose ship part request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the ship part selection
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.choosePartShip(nickname, choice);
    }
}
