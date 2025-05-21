package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class AddBatteryRequest extends ClientRequest{
    String nickname;
    int x, y;
    public AddBatteryRequest(String nickname, int x, int y) {
        super(nickname);
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.addBattery(nickname, x, y);
    }
}
