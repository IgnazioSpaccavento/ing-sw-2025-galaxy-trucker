package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class ActivateRequest extends ClientRequest{
    private final int idComponent;

    public ActivateRequest(String nickname, int idComponent) {
        super(nickname);
        this.idComponent = idComponent;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {server.activate(nickname, idComponent);}
}
