package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class RemoveComponentRequest extends ClientRequest{
    int x, y;
    public RemoveComponentRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.removeComponent(nickname, x, y);
    }
}
