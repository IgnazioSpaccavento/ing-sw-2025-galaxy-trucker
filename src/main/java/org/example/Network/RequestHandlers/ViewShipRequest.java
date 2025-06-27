package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for viewing another player's ship in detail.
 *
 * This class handles requests to display the specified player's ship to the requesting player.
 * The view process is delegated to the ServerManager which manages the ship view state.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ViewShipRequest extends ClientRequest {
    /** The name of the player whose ship is to be viewed */
    private final String targetPlayerName;

    /**
     * Constructs a new ViewShipRequest for the specified player and target player name.
     *
     * @param nickname the nickname of the player making the request
     * @param targetPlayerName the name of the player whose ship to view
     */
    public ViewShipRequest(String nickname, String targetPlayerName) {
        super(nickname);
        this.targetPlayerName = targetPlayerName;
    }

    /**
     * Handles the view ship request by delegating to the ServerManager.
     *
     * @param server the ServerManager instance that will process the ship view
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.viewShip(nickname, targetPlayerName);
    }
} 