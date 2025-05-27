package org.example.Network.RequestHandlers;

import org.example.Main.ServerManager;

import java.rmi.RemoteException;

public class ChoosePlanetRequest extends ClientRequest{
    String nickname;
    int planet;
    public ChoosePlanetRequest(String nickname, int planet){
        super(nickname);
        this.planet = planet;
    }
    @Override
    public void handle(ServerManager server) throws RemoteException {
        server.choosePlanet(nickname, planet);
    }
}
