package org.example.Network.Client;

import java.rmi.*;


/**
 * This interface is used to contact the Client about new updates
 */
public interface VirtualView extends Remote {
    int selectGame() throws RemoteException;
    int selectLevel() throws RemoteException;
    int selectPlayersNumber() throws RemoteException;
    void receiveMessage(String message) throws RemoteException;
    void receiveError(String err) throws RemoteException;
    String selectNickname() throws RemoteException;
    void associatePlayer(String nick, String color, int level) throws RemoteException;
}
