package org.example.AdventureCard;

import java.awt.*;
import java.util.*;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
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

    public void playCard(Player player, int outcome, boolean choice, List<MutablePair<Point, Integer>> batteries){
        int removedBatteries = 0;
        for(int i = 0; i < batteries.size(); i++){
            BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(batteries.get(i).getKey().x, batteries.get(i).getKey().y);
            battery.editBattery(-batteries.get(i).getValue());
            removedBatteries += batteries.get(i).getValue();
        }
        player.getShip().removeBatteries(removedBatteries);
        if (outcome == 0) {
            ///////////////////////////cannonateeeeeeeee
        }
        else if(outcome == 1 && choice) {
            player.setCredit(player.getCredit() + credit);
        }
    }

    public int getLostDays() {
        return lostDays;
    }

    public int getCannonStrength() {
        return cannonStrength;
    }
}