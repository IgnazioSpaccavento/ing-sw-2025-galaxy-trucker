package org.example.AdventureCard;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.SpecialCargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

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

    public void playCard(int index, int outcome, List<MutablePair<Point, Integer>> batteries, List<MutablePair<Point, List<Color>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo, List<MutablePair<Player, Integer>> ranking){
        int removedBatteries = 0;
        Player player = ranking.get(index).getKey();
        for(int i = 0; i < batteries.size(); i++){
            BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(batteries.get(i).getKey().x, batteries.get(i).getKey().y);
            battery.editBattery(-batteries.get(i).getValue());
            removedBatteries += batteries.get(i).getValue();
        }
        player.getShip().removeBatteries(removedBatteries);
        if (outcome == 0) {
            for(int j = 0; j < cargo.size(); j++){
                Component component = player.getShip().getComponent(cargo.get(j).getKey().x, cargo.get(j).getKey().y);
                if (component instanceof CargoHold cargoHold) {
                    for(int h = 0; h < cargo.get(j).getValue().size(); h++) {
                        cargoHold.removeCargo(cargo.get(j).getValue().get(h));
                    }
                }
                else if (component instanceof SpecialCargoHold specialCargoHold) {
                    for(int h = 0; h < cargo.get(j).getValue().size(); h++) {
                        specialCargoHold.removeCargo(cargo.get(j).getValue().get(h));
                    }
                }
            }
            removedBatteries = 0;
            for(int i = 0; i < batteries.size(); i++){
                BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(batteries_cargo.get(i).getKey().x, batteries_cargo.get(i).getKey().y);
                battery.editBattery(-batteries_cargo.get(i).getValue());
                removedBatteries += batteries_cargo.get(i).getValue();
            }
            player.getShip().removeBatteries(removedBatteries);
        }
        else if(outcome == 1) {
            stepBack(index, ranking);
            for(int j = 0; j < cargo.size(); j++){
                Component component = player.getShip().getComponent(cargo.get(j).getKey().x, cargo.get(j).getKey().y);
                if (component instanceof CargoHold cargoHold) {
                    for(int h = 0; h < cargo.get(j).getValue().size(); h++) {
                        cargoHold.addCargo(cargo.get(j).getValue().get(h));
                    }
                }
                else if (component instanceof SpecialCargoHold specialCargoHold) {
                    for(int h = 0; h < cargo.get(j).getValue().size(); h++) {
                        specialCargoHold.addCargo(cargo.get(j).getValue().get(h));
                    }
                }
            }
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