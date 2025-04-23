package org.example.Network.Lobby;


import org.example.Network.Server.VirtualServer;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class Lobby implements RemoteLobby {
    private final List<VirtualServer> activeServersRMI;

    public Lobby() throws RemoteException{
        activeServersRMI = new ArrayList<>();
    }

    @Override
    public synchronized List<String> getAvailableServersRMI() throws RemoteException {
        List<String> list = new ArrayList<>();
        int i = 0;
        for(VirtualServer vs : activeServersRMI)
            list.add("Game " + i + " level: " + vs.getGame().getLevel());
        return list;
    }

    @Override
    public synchronized VirtualServer getServerRMI(int index) throws RemoteException {
        if(index >= 0 && index < activeServersRMI.size())
            return activeServersRMI.get(index);
        return null;
    }

    @Override
    public synchronized void locateNewServer(VirtualServer server) throws RemoteException {
        activeServersRMI.add(server);
    }
}
