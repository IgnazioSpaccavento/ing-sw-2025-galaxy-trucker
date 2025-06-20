package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class PassRequest extends ClientRequest{

    public PassRequest(String nickname){
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.pass(nickname);
    }
}
