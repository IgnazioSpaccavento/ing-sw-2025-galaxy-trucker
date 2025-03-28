package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.EpidemicState;

import java.awt.*;
import java.util.List;

public class Epidemic extends AdventureCard {

    //NEL PLAY CARD SOLO CAMBIO DI STATO
    @Override
    public void playCard(Game game) {
        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        System.out.println(ranking.get(0).getKey().getNickname() + " drawed an Abandoned Station card!");
        game.setNewGameState(new EpidemicState());
    }
}