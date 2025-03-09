package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;

import java.awt.Color;
import java.util.*;
import org.example.Player;

public class AbandonedShip extends AdventureCard{
    private int numNeededAstronaut;
    private List<Color> cargo;
    private int lostDays;

    public AbandonedShip(int numNeededAstronaut, List<Color> cargo, int lostDays){
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.cargo = new ArrayList<>(cargo);
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking){
        for(int i=0; i<ranking.size(); i++){
            Player p = ranking.get(i).getKey();
            if(p.chooseLand()){
                p.chooseCargoToAdd(cargo);
                stepBack(ranking, i);
                break;
            }
        }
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
