package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class PickSmallDeckRequest extends ClientRequest{
    private final int deckIndex;
    public PickSmallDeckRequest(String nickname, int deckIndex){
        super(nickname);
        this.deckIndex = deckIndex;
    }

    @Override
    public void handle(ServerManager server) throws RemoteException {server.pickDeck(nickname, deckIndex);}
}
