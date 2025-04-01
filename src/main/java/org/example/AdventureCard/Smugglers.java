//package org.example.AdventureCard;
//
//import org.example.Components.BatteryComponent;
//import org.example.Components.CargoHold;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.Player;
//import org.example.States.SmugglersState;
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.List;
//
//public class Smugglers extends AdventureCard {
//    private final int lostCargo;
//    private final int lostDays;
//    private final List<Color> cargo;
//    private final int cannonStrength;
//
//    public Smugglers(int lostCargo, int lostDays, List<Color> cargo, int cannonStrength){
//        if (lostCargo < 1) {
//            throw new IllegalArgumentException("Lost cargo cannot be less than 1");
//        }
//        if (lostDays < 1) {
//            throw new IllegalArgumentException("Lost days cannot be less than 1");
//        }
//        this.lostCargo = lostCargo;
//        this.lostDays = lostDays;
//        this.cargo = new ArrayList<>();
//        this.cannonStrength = cannonStrength;
//    }
//
//    public void playCard(Game game, GameController controller) {game.setNewGameState(new SmugglersState(game, controller));}
//
//    public int getCannonStrength() {return cannonStrength;}
//
//    public int getLostCargo() {return lostCargo;}
//
//    public List<Color> getCargo() {return cargo;}
//
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
//        cargoHold.removeCargo(color);
//    }
//
//    public void removeBatteries(Player player, BatteryComponent battery) {
//        battery.removeBattery();
//    }
//
//    public void addCargo(Player player, Color color, CargoHold cargoHold) {
//        cargoHold.addCargo(color);
//    }
//
//    public void stepBack(int index, List<MutablePair<Player, Integer>> ranking) {
//        int newPosition = ranking.get(index).getValue() - lostDays;
//        for(int i = index + 1; i < ranking.size(); i++){
//            if(ranking.get(i).getValue() >= newPosition){
//                newPosition--;
//            }
//            else{
//                break;
//            }
//        }
//        ranking.get(index).setValue(newPosition);
//        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
//    }
//
//
//}