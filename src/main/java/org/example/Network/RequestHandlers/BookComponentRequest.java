package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class BookComponentRequest extends ClientRequest{
    public BookComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.bookComponent(nickname);
    }
}
