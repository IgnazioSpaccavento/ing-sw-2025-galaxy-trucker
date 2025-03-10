package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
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
        this.fire = new ArrayList<>();
        this.lostDays = lostDays;
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking) {
        Player leader = ranking.get(0).getKey();
        boolean defeated = false;
        List<Player> playersDefeated = new ArrayList<>();
        for (int i = 0; i < ranking.size() && !defeated; i++) {
            Player p = ranking.get(i).getKey();
            if (p.cannonStrength() > cannonStrength) {
                defeated = true;
                p.editCredit(credit);
                stepBack(i, ranking);
            }
            else if (p.cannonStrength() < cannonStrength) {
                playersDefeated.add(p);
            }
        }
        for(int i = 0; i < fire.size(); i++) {
            CannonFire f =  fire.get(i);
            //sceglie riga e colonna cannonata
            for (int j = 0; j < playersDefeated.size(); j++) {
                Player p1 = playersDefeated.get(j);
                p1.fireAttack(f.getDirection(), f.getDim(), line, column);
            }
        }
    }

    public void stepBack(int p, List<MutablePair<Player, Integer>> ranking){
        int newPosition = ranking.get(p).getValue() - this.lostDays;
        ranking.get(p).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }
}