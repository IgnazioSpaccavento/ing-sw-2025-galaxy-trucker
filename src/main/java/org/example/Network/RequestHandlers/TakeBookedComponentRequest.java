package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class TakeBookedComponentRequest extends ClientRequest{
    int index;
    public TakeBookedComponentRequest(String nickname, int index) {
        super(nickname);
        this.index = index;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.takeBookedComponent(nickname, index);
    }
}
