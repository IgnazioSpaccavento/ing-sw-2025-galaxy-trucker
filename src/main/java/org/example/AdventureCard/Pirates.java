package org.example.AdventureCard;

import java.util.*;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import org.example.Player;

public class Pirates extends AdventureCard{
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

    public void playCard(List<MutablePair<Player, Integer>> ranking) {
        boolean defeated = false;
        List<Player> playersDefeated = new ArrayList<>();
        for (int i = 0; i < ranking.size() && !defeated; i++) {
            Player p = ranking.get(i).getKey();
            if (p.declareCannonPower() > cannonStrength) {
                defeated = true;
                p.setCredit(p.getCredit() + credit);
                stepBack(ranking, i);
            }
            else if (p.declareCannonPower() < cannonStrength) {
                playersDefeated.add(p);
            }
        }
        for(int i = 0; i < fire.size(); i++) {
            CannonFire f =  fire.get(i);
            //sceglie riga e colonna cannonata
            for (int j = 0; j < playersDefeated.size(); j++) {
                Player p1 = playersDefeated.get(j);
                //p1.fireAttack(f.getDirection(), f.getDimension(), line, column);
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