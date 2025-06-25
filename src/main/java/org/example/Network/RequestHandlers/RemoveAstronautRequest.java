package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class RemoveAstronautRequest extends ClientRequest{
    int x, y;

    public RemoveAstronautRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.removeAstronaut(nickname, x, y);
    }
}
