package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for picking a small deck of adventure cards.
 * 
 * This class handles requests to select and view a small deck of adventure cards
 * by its index. The deck picking process is delegated to the ServerManager
 * which manages the deck selection and card display.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class PickSmallDeckRequest extends ClientRequest{
    /** The index of the small deck to pick */
    private final int deckIndex;
    
    /**
     * Constructs a new PickSmallDeckRequest for the specified player and deck index.
     * 
     * @param nickname the nickname of the player making the request
     * @param deckIndex the index of the small deck to pick
     */
    public PickSmallDeckRequest(String nickname, int deckIndex){
        super(nickname);
        this.deckIndex = deckIndex;
    }

    /**
     * Handles the pick small deck request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the deck picking
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {server.pickDeck(nickname, deckIndex);}
}
