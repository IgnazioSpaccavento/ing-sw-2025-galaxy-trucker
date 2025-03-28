package org.example.AdventureCard;

import org.example.*;
import org.example.DataStructures.MutablePair;
import org.example.States.*;

import java.util.ArrayList;
import java.util.Stack;
import java.util.List;
import java.util.Arrays;


public class OpenSpace extends AdventureCard {

    //NEL PLAY CARD SOLO CAMBIO DI STATO
    @Override
    public void playCard(Game game){
        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        System.out.println(ranking.get(0).getKey().getNickname() + " drawed an Open Space card!");
        game.setNewGameState(new OpenSpaceState());

        // Until everybody makes decisions
        List<MutablePair<Player, Integer>> step = new ArrayList<>();
        while(step.size() < ranking.size()){
            // Qualcuno dal cielo riempie la lista
        }
        game.stepForward(step);
        game.setNewGameState(new DrawCardState());
    }
}
