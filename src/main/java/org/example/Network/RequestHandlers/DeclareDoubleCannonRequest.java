package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class DeclareDoubleCannonRequest extends ClientRequest{
    int x, y;

    public DeclareDoubleCannonRequest(String nickname, int x ,int y){
        super(nickname);
        this.x = x;
        this.y = y;
    }
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.declareDoubleCannon(nickname, x, y);
    }
}
