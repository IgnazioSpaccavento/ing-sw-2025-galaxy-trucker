package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class StartGameRequest extends ClientRequest{
    public StartGameRequest(String nickname) {super(nickname);}

    @Override
    public void handle(ServerManager server) throws RemoteException {server.startGame(nickname);}
}
