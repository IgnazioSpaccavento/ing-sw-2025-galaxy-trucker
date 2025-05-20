package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class TakeUncoveredComponent extends ClientRequest{
    int index;
    public TakeUncoveredComponent(String nickname, int index) {
        super(nickname);
        this.index = index;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.takeUncoveredComponent(nickname, index);
    }
}
