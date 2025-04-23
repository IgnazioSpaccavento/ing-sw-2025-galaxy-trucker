package org.example.Network.Server;

import org.example.*;
import org.example.Network.Client.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServer extends Remote {
    void startGame() throws RemoteException;
    void connect(VirtualView client) throws RemoteException, IllegalAccessException;
    void drawCard(String nickname) throws RemoteException;
}
