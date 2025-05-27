package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class PrintBookedComponent extends ClientRequest{
    public PrintBookedComponent(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.printBookedComponent(nickname);
    }
}
