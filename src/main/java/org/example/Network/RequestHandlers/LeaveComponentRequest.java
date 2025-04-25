package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class LeaveComponentRequest extends ClientRequest{
    public LeaveComponentRequest(String nickname) {
        super(nickname);
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.leaveComponent(nickname);
    }
}
