package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class GetHelpRequest extends ClientRequest{

    public GetHelpRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.getHelp(nickname);
    }
}
