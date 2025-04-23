package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ReadyRequest extends ClientRequest{
    public ReadyRequest(String applicant) {
        super(applicant);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.ready(applicant);
    }
}
