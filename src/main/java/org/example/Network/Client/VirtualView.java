package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;

import java.rmi.*;


/**
 * This interface is used to contact the Client about new updates
 */
public interface VirtualView extends Remote {
    public void showUpdate() throws RemoteException;
    public void showCard(AdventureCard card) throws RemoteException;
}
