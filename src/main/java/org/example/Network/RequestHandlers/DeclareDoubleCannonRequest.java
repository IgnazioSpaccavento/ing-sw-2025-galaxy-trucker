package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class DeclareDoubleCannonRequest extends ClientRequest{
    String nickname;
    int x, y;

    public DeclareDoubleCannonRequest(String nickname, int x ,int y){
        super(nickname);
        this.x = x;
        this.y = y;
    }
    @Override
    public void handle(RMIServer server) throws RemoteException {

    }
}
