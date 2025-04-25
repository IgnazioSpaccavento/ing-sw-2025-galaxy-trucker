package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class BookComponentRequest extends ClientRequest{
    public BookComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.bookComponent(nickname);
    }
}
