package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ThrowDicesRequest extends ClientRequest{
    String nickname;
    public ThrowDicesRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.throwDices(nickname);
    }
}
