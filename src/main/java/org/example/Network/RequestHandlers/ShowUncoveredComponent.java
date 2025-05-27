package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ShowUncoveredComponent extends ClientRequest{
    public ShowUncoveredComponent(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.showUncoveredComponent(nickname);
    }
}
