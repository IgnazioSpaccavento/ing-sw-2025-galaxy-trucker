package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class TakeBookedComponentRequest extends ClientRequest{
    int index;
    public TakeBookedComponentRequest(String nickname, int index) {
        super(nickname);
        this.index = index;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.takeBookedComponent(nickname, index);
    }
}
