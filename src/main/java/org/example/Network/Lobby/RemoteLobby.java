package org.example.Network.Lobby;

import org.example.Network.Server.VirtualServer;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemoteLobby extends Remote {
    List<String> getAvailableServersRMI() throws RemoteException;
    VirtualServer getServerRMI(int index) throws RemoteException;
    void locateNewServer(VirtualServer server) throws RemoteException;
}
