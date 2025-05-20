package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ShowUncoveredComponent extends ClientRequest{
    public ShowUncoveredComponent(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.showUncoveredComponent(nickname);
    }
}
