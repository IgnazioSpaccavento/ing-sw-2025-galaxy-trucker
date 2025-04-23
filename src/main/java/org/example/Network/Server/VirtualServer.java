package org.example.Network.Server;

import org.example.*;
import org.example.Network.Client.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServer extends Remote {
    void createNewRequest(ClientRequest request) throws RemoteException;
    void chat(String nickname, String message) throws RemoteException;
    void getGameState() throws RemoteException;
    void startGame(String nickname) throws RemoteException;
    void initGame() throws RemoteException;
    void connect(VirtualView client) throws RemoteException, IllegalAccessException;
    void drawCard(String nickname) throws RemoteException;
}
