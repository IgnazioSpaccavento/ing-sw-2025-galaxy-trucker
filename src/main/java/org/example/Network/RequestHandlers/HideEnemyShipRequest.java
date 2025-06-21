package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class HideEnemyShipRequest extends ClientRequest {
    public HideEnemyShipRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.hideEnemyShip(nickname);
    }
} 