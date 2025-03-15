package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;

import java.awt.Color;
import java.util.*;
import org.example.Player;

public class AbandonedShip extends AdventureCard{
    private int numNeededAstronaut;
    private final int reward;
    private int lostDays;

    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays){
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.reward = reward;
    }

    public int getNumNeededAstronaut() {
        return numNeededAstronaut;
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking, int i){
        stepBack(ranking, i);
        Player p = ranking.get(i).getKey();
        p.setCredit(p.getCredit() + this.reward);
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
