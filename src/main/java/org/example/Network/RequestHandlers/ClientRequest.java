package org.example.Network.RequestHandlers;

import java.io.Serializable;
import java.rmi.RemoteException;

import org.example.Main.ServerManager;

/**
 * Abstract base class for all client request handlers in the Galaxy Trucker network system.
 * 
 * This class provides the foundation for the command pattern implementation used to handle
 * client requests in a thread-safe manner. Each concrete request class extends this base
 * class and implements the specific behavior for different game actions.
 * 
 * The class implements Serializable to allow requests to be transmitted over the network
 * and maintains the player's nickname for request identification and processing.
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public abstract class ClientRequest implements Serializable {
    /** The nickname of the player making the request */
    protected final String nickname;

    /**
     * Constructs a new ClientRequest with the specified player nickname.
     * 
     * @param nickname the nickname of the player making the request
     */
    public ClientRequest(String nickname) {
        this.nickname = nickname;
    }

    /**
     * Handles the request by delegating to the appropriate ServerManager method.
     * 
     * This abstract method must be implemented by all concrete request classes.
     * It defines the contract for processing client requests in a consistent manner.
     * 
     * @param server the ServerManager instance that will process the request
     * @throws RemoteException if there are communication issues during request processing
     */
    public abstract void handle(ServerManager server) throws RemoteException;
    
    /**
     * Returns the nickname of the player who made this request.
     * 
     * @return the player's nickname
     */
    public String getNickname() {return nickname;}
}

