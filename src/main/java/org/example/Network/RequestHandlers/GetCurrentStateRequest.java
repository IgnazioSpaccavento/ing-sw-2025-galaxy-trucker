package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class GetCurrentStateRequest extends ClientRequest{
    public GetCurrentStateRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {server.getGameState(nickname);}
}
