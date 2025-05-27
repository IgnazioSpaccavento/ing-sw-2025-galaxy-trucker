package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class AddCargoRequest extends ClientRequest{
    String nickname;
    String color;
    int x, y;

    public AddCargoRequest(String nickname, String color, int x, int y) {
        super(nickname);
        this.color = color;
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.addCargo(nickname, color, x, y);
    }
}
