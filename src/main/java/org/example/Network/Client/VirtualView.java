package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Player;

import java.awt.*;
import java.rmi.*;


/**
 * This interface is used to contact the Client about new updates
 */
public interface VirtualView extends Remote {
    public int selectGame() throws RemoteException;
    public int selectLevel() throws RemoteException;
    public void receiveMessage(String message) throws RemoteException;
    public void showCard(AdventureCard card) throws RemoteException;
    public String selectNickname() throws RemoteException;
    public void associatePlayer(String nick, String color, int level) throws RemoteException;
}
