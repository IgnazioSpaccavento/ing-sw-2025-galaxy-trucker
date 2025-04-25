package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class TakeComponentRequest extends ClientRequest{
    public TakeComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.takeComponent(nickname);
    }
}
