package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for drawing adventure cards from the deck.
 * 
 * This class handles requests to draw adventure cards from the game deck.
 * The drawing process is delegated to the ServerManager which manages the deck
 * and handles the card distribution to players.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class DrawCardRequest extends ClientRequest {
    /**
     * Constructs a new DrawCardRequest for the specified player.
     * 
     * @param nickname the nickname of the player making the request
     */
    public DrawCardRequest(String nickname) {
        super(nickname);
    }

    /**
     * Handles the draw card request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the card drawing
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {server.drawCard(nickname);}
}
