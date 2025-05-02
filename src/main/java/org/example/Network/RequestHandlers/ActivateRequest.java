package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ActivateRequest extends ClientRequest{
    int x, y;

    public ActivateRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {server.activate(nickname, x, y);}
}
