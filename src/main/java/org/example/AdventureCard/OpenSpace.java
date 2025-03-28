package org.example.AdventureCard;

import org.example.DataStructures.*;
import org.example.*;
import org.example.Components.*;
import org.example.States.OpenSpaceState;

import java.util.ArrayList;
import java.util.List;

public class OpenSpace extends AdventureCard {
    List<Integer> actions;
    public OpenSpace(){
        actions = new ArrayList<>();
        actions.add(0); // choosing engines phase
        actions.add(1); // choosing battery components phase
    }

    public void playCard(Game game) {

    }

    /*
    Non va bene passare raking, play card serve solo a impostare lo stato
    public void playCard(Game game, List<Player> ranking){
        Player leader = ranking.get(0);
        System.out.println(leader.getNickname() + " drawed an Open Space card!");
        game.setNewGameState(new OpenSpaceState());
        // display card
        // I giocatori possono iniziare a scegliere i componenti motore
        // Attende che tutti i giocatore abbiano finito la loro scelta
        

    }*/
}
