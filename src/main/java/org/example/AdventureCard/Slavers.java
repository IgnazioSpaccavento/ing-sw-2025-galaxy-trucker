package org.example.AdventureCard;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Player;

import java.awt.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Slavers extends AdventureCard{
    private int numLostAstronauts;
    private int lostDays;
    private int credit;
    private int cannonStrength;

    public Slavers(int numLostAstronauts, int lostDays, int credit, int cannonStrength){
        if (lostDays < 1) {
            throw new IllegalArgumentException("Lost days cannot be less than 1");
        }
        this.numLostAstronauts = numLostAstronauts;
        this.lostDays = lostDays;
        this.credit = credit;
        this.cannonStrength = cannonStrength;
    }

    public void playCard(int index, int outcome, boolean choice, List<MutablePair<Point, Integer>> batteries, List<MutablePair<Point, Integer>> astronauts, List<MutablePair<Player, Integer>> ranking){
        Player player = ranking.get(index).getKey();
        for(int i = 0; i < batteries.size(); i++){
            player.getShip().removeBatteries(batteries.get(i).getKey().x, batteries.get(i).getKey().y, batteries.get(i).getValue());
        }
        if (outcome == 0) {
            int removedAstronauts = 0;
            for(int j = 0; j < astronauts.size(); j++){
                player.getShip().removeAstronaut(astronauts.get(j).getKey().x, astronauts.get(j).getKey().y, astronauts.get(j).getValue());
            }
        }
        else if(outcome == 1 && choice) {
            player.setCredit(player.getCredit() + credit);
            stepBack(index, ranking);
        }
    }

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