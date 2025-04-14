package org.example.RMI;

import org.example.*;
import org.example.Components.*;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServer extends Remote {
    void connect(VirtualView client) throws RemoteException;
    void drawCard(Player player) throws RemoteException;
    void startGame() throws RemoteException;
}
