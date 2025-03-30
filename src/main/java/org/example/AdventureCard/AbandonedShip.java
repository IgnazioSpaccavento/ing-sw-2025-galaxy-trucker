package org.example.AdventureCard;

import org.example.Components.Cabine;
import org.example.Components.Component;

import java.awt.*;
import java.util.*;
import java.util.List;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.Player;
import org.example.States.AbandonedShipState;

public class AbandonedShip extends AdventureCard {
    private int numNeededAstronaut;
    private final int reward;
    private int lostDays;

    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays){
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.reward = reward;
    }

    public void playCard(Game game){
        game.setNewGameState(new AbandonedShipState());
    }

    public void giveCredit(Player player){
        player.setCredit(player.getCredit() + reward);
    }

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){
        for(MutablePair<Point, Integer> cabine : astronaut){
            Integer x = cabine.getKey().x;
            Integer y = cabine.getKey().y;
            //player.getShip().removeAstronaut(x, y, cabine.getValue());
        }
        GameController.game.stepBack(player, lostDays);
    }
}
