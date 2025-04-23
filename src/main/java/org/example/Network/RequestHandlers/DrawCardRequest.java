package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class DrawCardRequest extends ClientRequest {
    public DrawCardRequest(String applicant) {
        super(applicant);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.drawCard(applicant);
    }
}
