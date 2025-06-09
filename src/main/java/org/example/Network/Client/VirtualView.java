package org.example.Network.Client;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;


public interface VirtualView extends Remote {
    void associatePlayer(String nick, String color, int level) throws RemoteException;

    int chooseMode() throws RemoteException;

    void ping() throws RemoteException;

    void receiveError(String err) throws RemoteException;
    void receiveMessage(String message) throws RemoteException;

    void runGUI() throws RemoteException;
    void runTUI() throws RemoteException;

    String selectColor(List<String> availableColors) throws RemoteException;
    String selectGame() throws RemoteException;
    String selectGameName() throws RemoteException;
    int selectLevel() throws RemoteException;
    String selectNickname() throws RemoteException;
    int selectPlayersNumber() throws RemoteException;
    void setGameName(String gameName) throws RemoteException;
}
