package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ChoosePartShipRequest extends ClientRequest{
    int choice;
    public ChoosePartShipRequest(String nickname, int choice){
        super(nickname);
        this.choice = choice;
    }
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.choosePlanet(nickname, choice);
    }
}
