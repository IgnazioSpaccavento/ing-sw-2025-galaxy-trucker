package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.*;
import java.util.List;

import org.example.Game;
import org.example.Player;

public class AbandonedShip extends AdventureCard {
    private int numNeededAstronaut;
    private final int reward;
    private int lostDays;

    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays){
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.reward = reward;
    }


    @Override
    public void playCard(Game game, List<Player> ranking) {

    }

    public int getNumNeededAstronaut() {
        return numNeededAstronaut;
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer, List<MutablePair<Point, Integer>> cabineRemoved){
        Player p = ranking.get(indexOfPlayer).getKey();
        p.setCredit(p.getCredit() + this.reward);
        for(MutablePair<Point, Integer> cabine : cabineRemoved){
            Integer x = cabine.getKey().x;
            Integer y = cabine.getKey().y;
            p.getShip().removeAstronaut(x, y, cabine.getValue());
        }
        stepBack(ranking, indexOfPlayer);
    }

    public void stepBack(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer){
        int newPosition = ranking.get(indexOfPlayer).getValue() - this.lostDays;
        for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }else{
                break;
            }
        }
        ranking.get(indexOfPlayer).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

}
