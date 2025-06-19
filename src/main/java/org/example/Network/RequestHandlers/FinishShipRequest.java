package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class FinishShipRequest extends ClientRequest {
    String nickname;
    int position;

    public FinishShipRequest(String nickname, int position) {
        super(nickname);
        this.position = position;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.finishShip(nickname, position);
    }
}
