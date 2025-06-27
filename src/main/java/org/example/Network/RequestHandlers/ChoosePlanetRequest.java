package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Request handler for choosing a planet to land on during the game.
 * 
 * This class handles requests to select a planet by its index for landing actions.
 * The selection process is delegated to the ServerManager which processes the planet choice.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ChoosePlanetRequest extends ClientRequest{
    /** The index of the planet to choose */
    int planet;
    
    /**
     * Constructs a new ChoosePlanetRequest for the specified player and planet index.
     * 
     * @param nickname the nickname of the player making the request
     * @param planet the index of the planet to choose
     */
    public ChoosePlanetRequest(String nickname, int planet){
        super(nickname);
        this.planet = planet;
    }
    
    /**
     * Handles the choose planet request by delegating to the ServerManager.
     * 
     * @param server the ServerManager instance that will process the planet selection
     * @throws RemoteException if there are communication issues during processing
     */
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.choosePlanet(nickname, planet);
    }
}
