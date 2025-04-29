package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class RemoveBatteryRequest extends ClientRequest{
    String nickname;
    int x, y;

    public RemoveBatteryRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.removeBattery(nickname, x, y);
    }
}
