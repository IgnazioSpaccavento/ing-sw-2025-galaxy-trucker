package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ChooseDoubleEngineRequest extends ClientRequest{
    String nickname;
    int x, y, r, c;
    public ChooseDoubleEngineRequest(String nickname, int x, int y, int r, int c){
        super(nickname);
        this.x = x;
        this.y = y;
        this.r = r;
        this.c = c;
    }


    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.chooseDoubleEngine(nickname, x, y, r, c);
    }
}
