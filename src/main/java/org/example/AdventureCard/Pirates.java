package org.example.AdventureCard;

import java.util.*;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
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

    public void playCard(Game game, GameController controller) {

    }

    public List<CannonFire> getCannonFire() {return fire;}

    public int getCannonStrength() {
        return cannonStrength;
    }

    public void giveCredit(Player player) {player.setCredit(player.getCredit() + credit);}

    
    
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

    public void removeBattery(Player player, BatteryComponent battery) {
        battery.setAvailable(battery.getAvailability() - 1);
    }

    @Override
    public void playCard(Game game) {

    }

    @Override
    public void nextState() {

    }

    @Override
    public void playerWhoChose(int playerWhoChose) {

    }

    @Override
    public void endCard() {

    }

    @Override
    public void stepBack(Player player) {

    }
}