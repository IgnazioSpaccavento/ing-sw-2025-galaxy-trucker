package org.example.Network.RequestHandlers;

import java.rmi.RemoteException;

import org.example.Main.ServerManager;

public class ChoosePartShipRequest extends ClientRequest{
    int choice;
    public ChoosePartShipRequest(String nickname, int choice){
        super(nickname);
        this.choice = choice;
    }
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.choosePartShip(nickname, choice);
    }
}
