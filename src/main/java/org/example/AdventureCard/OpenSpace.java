package org.example.AdventureCard;

import org.example.DataStructures.*;
import org.example.*;
import org.example.Components.*;
import org.example.States.OpenSpaceState;

import java.util.List;

public class OpenSpace extends AdventureCard {
    public void playCard(Game game, List<Player> ranking){
        game.setNewGameState(new OpenSpaceState());
        Player leader = ranking.get(0);
        System.out.println(leader.getNickname() + " drawed an Open Space card!");
    }
}
