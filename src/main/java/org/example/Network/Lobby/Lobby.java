package org.example.Network.Lobby;


import org.example.Game;
import org.example.Network.Server.VirtualServer;

import java.rmi.Remote;
import java.util.ArrayList;
import java.util.List;

public class Lobby{
    private List<Game> activeGames;

    public Lobby(){
        activeGames = new ArrayList<>();
    }

    public Game getGame(int index){
        return activeGames.get(index);
    }


}
