package org.example.AdventureCard;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Smugglers extends AdventureCard {
    private final int lostCargo;
    private final int lostDays;
    private final List<Color> cargo;
    private final int cannonStrength;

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

    public void playCard(Game game) {

    }

    /*
    public void playCard(int index, int outcome, List<MutablePair<Point, Integer>> batteries, List<MutablePair<Point, List<Color>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo, List<MutablePair<Player, Integer>> ranking){
        Player player = ranking.get(index).getKey();
        for(int i = 0; i < batteries.size(); i++){
            player.getShip().removeBatteries(batteries.get(i).getKey().x, batteries.get(i).getKey().y, batteries.get(i).getValue());
        }
        if (outcome == 0) {  //se ha perso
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
            for(int i = 0; i < batteries_cargo.size(); i++){
                player.getShip().removeBatteries(batteries_cargo.get(i).getKey().x, batteries_cargo.get(i).getKey().y, batteries_cargo.get(i).getValue());
            }
        }
        else if(outcome == 1) {  //se ha vinto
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
*/
    public int getCannonStrength() {return cannonStrength;}

    public int getLostCargo() {return lostCargo;}

    public List<Color> getCargo() {return cargo;}

    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        cargoHold.removeCargo(color);
    }

    public void removeBatterie(Player player, BatteryComponent battery) {
        battery.setAvailable(battery.getAvailability() - 1);
    }

    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        cargoHold.addCargo(color);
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