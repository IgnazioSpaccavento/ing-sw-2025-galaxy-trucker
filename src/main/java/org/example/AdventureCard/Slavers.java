package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Player;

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
            if (p.declareCannonPower() > cannonStrength) { //il giocatore sceglie qua se attivare doppi cannoni e quindi sceglie se sconfiggere schiavisti o no (non si può fare mai nella vita)
                defeated = true;
                p.setCredit(p.getCredit() + credit);
                stepBack(ranking, i);
            } else if (p.declareCannonPower() < cannonStrength) {
                p.chooseAstronautToDelete(numLostAstronauts);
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