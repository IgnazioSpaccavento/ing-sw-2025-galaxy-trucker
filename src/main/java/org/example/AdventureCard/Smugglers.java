package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.awt.Color;

public class Smugglers extends AdventureCard{
    private int lostCargo;
    private int lostDays;
    private List<Color> cargo;
    private int cannonStrength;

    public Smugglers(int lostCargo, int lostDays, List<Color> cargo, int cannonStrength){
        if (lostCargo < 1) {
            throw new IllegalArgumentException("Lost cargo cannot be less than 1");
        }
        if (lostDays < 1) {
            throw new IllegalArgumentException("Lost days cannot be less than 1");
        }
        this.lostCargo = lostCargo;
        this.lostDays = lostDays;
        this.cargo = new ArrayList<>();
        this.cannonStrength = cannonStrength;
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking){
        boolean defeated = false;
        for(int i = 0; i < ranking.size() && !defeated; i++){
            Player p = ranking.get(i).getKey();
            if (p.declareCannonPower() > cannonStrength) {
                defeated = true;
                p.chooseCargoToAdd(cargo);
                stepBack(ranking, i);
            }
            else if(p.declareCannonPower() < cannonStrength) {
                p.getShip().removeCargo(lostCargo);
            }
        }
    }

    public void stepBack(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer){
        int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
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