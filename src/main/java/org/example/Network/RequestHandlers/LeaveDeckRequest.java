package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class LeaveDeckRequest extends ClientRequest{
    public LeaveDeckRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.leaveDeck(nickname);
    }
} 