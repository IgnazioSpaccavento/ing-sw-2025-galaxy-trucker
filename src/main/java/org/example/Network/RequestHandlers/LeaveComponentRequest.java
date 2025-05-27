package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class LeaveComponentRequest extends ClientRequest{
    public LeaveComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.leaveComponent(nickname);
    }
}
