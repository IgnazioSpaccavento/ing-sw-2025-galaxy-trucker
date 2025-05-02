package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class PassRequest extends ClientRequest{
    String nickname;

    public PassRequest(String nickname){
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.pass(nickname);
    }
}
