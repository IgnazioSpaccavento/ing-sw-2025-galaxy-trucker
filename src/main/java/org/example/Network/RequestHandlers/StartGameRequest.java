package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class StartGameRequest extends ClientRequest{

    public StartGameRequest(String applicant) {
        super(applicant);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.startGame(applicant);
    }
}
