package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ShiftComponentRequest extends ClientRequest{
    public ShiftComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.shiftComponent(nickname);
        server.printTookComponent(nickname);
    }
}
