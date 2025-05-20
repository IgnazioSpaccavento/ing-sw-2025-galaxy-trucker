package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class PrintBookedComponent extends ClientRequest{
    public PrintBookedComponent(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.printBookedComponent(nickname);
    }
}
