package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class GetCurrentStateRequest extends ClientRequest{
    public GetCurrentStateRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {server.getGameState(nickname);}
}
