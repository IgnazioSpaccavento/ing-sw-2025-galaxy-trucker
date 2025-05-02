package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ThrowDicesRequest extends ClientRequest{
    String nickname;
    public ThrowDicesRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.throwDices(nickname);
    }
}
