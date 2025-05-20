package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class GetShipLegend extends ClientRequest{
    public GetShipLegend(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.getShipLegend(nickname);
    }
}
