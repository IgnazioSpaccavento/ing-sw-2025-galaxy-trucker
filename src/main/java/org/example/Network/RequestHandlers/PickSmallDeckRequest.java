package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.rmi.RemoteException;

public class PickSmallDeckRequest extends ClientRequest{
    private final int deckIndex;
    public PickSmallDeckRequest(String applicant, int deckIndex){
        super(applicant);
        this.deckIndex = deckIndex;
    }

    @Override
    public void handle(RMIServer server) throws RemoteException {
        server.pickDeck(applicant, deckIndex);
    }
}
