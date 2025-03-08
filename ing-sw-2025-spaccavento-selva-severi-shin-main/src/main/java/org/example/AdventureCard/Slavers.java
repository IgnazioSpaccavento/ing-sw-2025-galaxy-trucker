package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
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

    public void playCard(List<MutablePair<Player, Integer>> ranking){
        boolean defeated = false;
        for(int i = 0; i < ranking.size() && !defeated; i++){
            Player p = ranking.get(i).getKey();
            if (p.cannonStrenght() > cannonStrength) { //il giocatore sceglie qua se attivare doppi cannoni e quindi sceglie se sconfiggere schiavisti o no (non si può fare mai nella vita)
                defeated = true;
                p.editCredit(credit);
                stepBack(i, ranking);
            }
            else if (p.cannonStrenght() < cannonStrength) {
                p.removeAstronauts(numLostAstronauts);
            }
        }
    }

    public void stepBack(int p, List<MutablePair<Player, Integer>> ranking){
        int newPosition = ranking.get(p).getValue() - this.lostDays;
        ranking.get(p).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

}