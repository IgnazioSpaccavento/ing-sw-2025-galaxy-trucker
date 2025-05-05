package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ChooseCabineRequest extends ClientRequest{
    String nickname;
    int x, y;

    public ChooseCabineRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.chooseCabine(nickname, x, y);
    }
}
