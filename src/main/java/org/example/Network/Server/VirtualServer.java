package org.example.Network.Server;

import org.example.*;
import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServer extends Remote {
    Game getGame() throws RemoteException;
    void createNewRequest(ClientRequest request) throws RemoteException;
    void pickDeck(String nickname, int deckIndex) throws RemoteException;
    void putComponent(String nickname, int row, int col) throws RemoteException;
    void bookComponent(String nickname) throws RemoteException;
    void shiftComponent(String nickname) throws RemoteException;
    void takeComponent(String nickname) throws RemoteException;
    void leaveComponent(String nickname) throws RemoteException;
    void takeBookedComponent(String nickname, int index) throws RemoteException;
    void activate(String nickname, int idComponent) throws RemoteException;
    void ready(String nickname) throws RemoteException;
    void chat(String nickname, String message) throws RemoteException;
    void getGameState(String nickname) throws RemoteException;
    void startGame(String nickname) throws RemoteException;
    void initGame() throws RemoteException;
    void connect(VirtualView client) throws RemoteException, IllegalAccessException;
    void drawCard(String nickname) throws RemoteException;
}
