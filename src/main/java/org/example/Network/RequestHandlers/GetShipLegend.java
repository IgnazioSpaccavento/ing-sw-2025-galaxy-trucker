package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class GetShipLegend extends ClientRequest{
    public GetShipLegend(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.getShipLegend(nickname);
    }
}
