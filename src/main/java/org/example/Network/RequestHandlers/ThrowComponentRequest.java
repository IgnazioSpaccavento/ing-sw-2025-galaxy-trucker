package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ThrowComponentRequest extends ClientRequest{

    public ThrowComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.throwComponent(nickname);
    }
}
