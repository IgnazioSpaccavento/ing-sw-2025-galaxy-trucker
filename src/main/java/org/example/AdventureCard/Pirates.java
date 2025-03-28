package org.example.AdventureCard;

import java.awt.*;
import java.util.*;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

public class Pirates extends AdventureCard {
    private int cannonStrength;
    private int credit;
    private List<CannonFire> fire;
    private int lostDays;

    public Pirates(int cannonStrength, int credit, List<CannonFire> fire, int lostDays){

        if (lostDays < 1) {
            throw new IllegalArgumentException("Lost days cannot be less than 1");
        }
        this.cannonStrength = cannonStrength;
        this.credit = credit;
        this.fire = new ArrayList<>(fire);
        this.lostDays = lostDays;
    }

    public void playCard(Game game) {

    }

    /*
    public void playCard(int index, int outcome, List<MutablePair<Point, Integer>> batteries, List<MutablePair<Player, Integer>> ranking){
        Player player = ranking.get(index).getKey();
        for(int i = 0; i < batteries.size(); i++){
            player.getShip().removeBatteries(batteries.get(i).getKey().x, batteries.get(i).getKey().y, batteries.get(i).getValue());
        }
        if (outcome == 0) { //se ha perso
            ///////////////////////////cannonateeeeeeeee
        }
        else if(outcome == 1) { //se ha vinto
            player.setCredit(player.getCredit() + credit);
            stepBack(index, ranking);
        }
    }
    */

    public List<CannonFire> getCannonFire() {return fire;}

    public int getCannonStrength() {
        return cannonStrength;
    }

    public void stepBack(int index, List<MutablePair<Player, Integer>> ranking) {
        int newPosition = ranking.get(index).getValue() - lostDays;
        for(int i = index + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }
            else{
                break;
            }
        }
        ranking.get(index).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }
}