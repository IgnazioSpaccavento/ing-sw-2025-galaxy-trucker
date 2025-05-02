package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class RemoveCargoRequest extends ClientRequest{
    String nickname, color;
    int x, y;
    public RemoveCargoRequest(String nickname, String color, int x, int y) {
        super(nickname);
        this.color = color;
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.removeCargo(nickname, color, x, y);
    }
}
