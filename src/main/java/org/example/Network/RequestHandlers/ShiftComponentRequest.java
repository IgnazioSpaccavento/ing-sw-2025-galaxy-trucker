package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ShiftComponentRequest extends ClientRequest{
    public ShiftComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.shiftComponent(nickname);
        server.printTookComponent(nickname);
    }
}
