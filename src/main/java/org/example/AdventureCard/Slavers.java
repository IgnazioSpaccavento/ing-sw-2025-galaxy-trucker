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

    public void playCard(Player player, int outcome, boolean choice, List<MutablePair<Point, Integer>> batteries, List<MutablePair<Point, Integer>> astronauts){
        int removedBatteries = 0;
        for(int i = 0; i < batteries.size(); i++){
            BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(batteries.get(i).getKey().x, batteries.get(i).getKey().y);
            battery.editBattery(-batteries.get(i).getValue());
            removedBatteries += batteries.get(i).getValue();
        }
        player.getShip().removeBatteries(removedBatteries);
        if (outcome == 0) {
            int removedAstronauts = 0;
            for(int j = 0; j < astronauts.size(); j++){
                Cabine cabine = (Cabine) player.getShip().getComponent(astronauts.get(j).getKey().x, astronauts.get(j).getKey().y);
                if (cabine.hasBrownAlien()) {
                    cabine.removeBrown();
                }
                else if (cabine.hasPurpleAlien()) {
                    cabine.removePurple();
                }
                else {
                    for(int o = 0; o < astronauts.get(j).getValue(); o++) {cabine.removeAstronaut();} //senza senso
                }
                removedAstronauts += astronauts.get(j).getValue();
            }
            player.getShip().editAstronauts(removedAstronauts);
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