package org.example.Network.Server;

import org.example.*;
import org.example.Network.Client.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServer extends Remote {
    void connect(VirtualView client) throws RemoteException;
    void drawCard(Player player) throws RemoteException;
    void startGame() throws RemoteException;
}
