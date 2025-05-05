package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class DeselectDoubleCannonRequest extends ClientRequest{
    String nickname;
    int x, y, r, c;
    public DeselectDoubleCannonRequest(String nickname, int x, int y, int r, int c) {
        super(nickname);
        this.x = x;
        this.y = y;
        this.r = r;
        this.c = c;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.deselectDoubleCannon(nickname, x, y, r, c);
    }
}
