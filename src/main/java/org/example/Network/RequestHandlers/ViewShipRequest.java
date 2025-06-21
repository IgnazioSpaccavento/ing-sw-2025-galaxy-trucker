package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ViewShipRequest extends ClientRequest {
    private final String targetPlayerName;

    public ViewShipRequest(String nickname, String targetPlayerName) {
        super(nickname);
        this.targetPlayerName = targetPlayerName;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.viewShip(nickname, targetPlayerName);
    }
} 