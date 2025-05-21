package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class PutComponentRequest extends ClientRequest{
    int row, col;
    public PutComponentRequest(String nickname, int row, int col){
        super(nickname);
        this.row = row;
        this.col = col;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.putComponent(nickname, row, col);
    }


}
