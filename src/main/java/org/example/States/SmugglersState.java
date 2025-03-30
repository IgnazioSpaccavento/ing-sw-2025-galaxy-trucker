package org.example.States;

import org.example.AdventureCard.Smugglers;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.GameState;
import org.example.Player;

import java.awt.Point;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;


public class SmugglersState extends GameState {

    private Stack<String> phases;
    private int currentPlayer;
    int removedElements;
    int cannonPower;

    public SmugglersState() {
        super();
        this.phases = new Stack<>();
        phases.addAll(Arrays.asList("Declare Cannon Power"));
        this.currentPlayer = 0;
    }

    public void declareSingleCannon(Player player, SingleCannon cannon) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Declare Cannon Power")){
            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
        }
        Player p = game.getRanking().get(currentPlayer).getKey();
        if(!p.equals(player)) {
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        }
        if (cannon.getFront() == ConnectionType.FUNCTION) {
            cannonPower++;
        } else {
            cannonPower += 0.5;
        }
    }

    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Declare Cannon Power")){
            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
        }
        Player p = game.getRanking().get(currentPlayer).getKey();
        if(!p.equals(player)) {
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        }
        if(!controller.checkBattery(player, battery)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        if (cannon.getFront() == ConnectionType.FUNCTION) {
            cannonPower += 2;
        } else {
            cannonPower++;
        }
    }

    public void declarePurpleAlien(Player player, Cabine cabine) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Declare Cannon Power")){
            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
        }
        Player p = game.getRanking().get(currentPlayer).getKey();
        if(!p.equals(player)) {
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        }
        if(!cabine.hasPurpleAlien()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cabine");
        }
        cannonPower += 2;
    }

    // funzione quando ha finito di dichiarare la potenza di fuoco :
    public void declareCannonPower(Player player) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Declare Cannon Power")){
            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
        }
        Player p = game.getRanking().get(currentPlayer).getKey();
        if(!p.equals(player)) {
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        }
        Smugglers card = (Smugglers) game.getDeck().peek();
        if (cannonPower > card.getCannonStrength()) {
            phases.pop();
            phases.push("Choose To Attack");
        } else if (cannonPower < card.getCannonStrength()) {
            phases.pop();
            phases.push("Defeat");
        }
    }

    public void chooseToAttack(Player player, boolean choice) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Choose To Attack")){
            throw new IllegalStateException(player.getNickname() + ", you can't choose to attack now");
        }
        phases.pop();
        if (choice) {
            phases.push("Victory");
        }
        //finire carta
    }

    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Victory")){
            throw new IllegalStateException(player.getNickname() + ", you can't take the won cargo now");
        }
        Smugglers card = (Smugglers) game.getDeck().peek();
        if(!card.getCargo().contains(color)){
            throw new IllegalStateException(player.getNickname() + ", you didn't select a correct cargo");
        }
        if(!controller.checkAddCargo(player, color, cargoHold)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select an available cargoHold");
        }
        card.addCargo(player, color, cargoHold);
    }

    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Defeat")){
            throw new IllegalStateException(player.getNickname() + ", you can't remove the lost cargo now");
        }
        if(!controller.checkRemovedCargo(player, color, cargoHold)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        Smugglers card = (Smugglers) game.getDeck().peek();
        card.removeCargo(player, color, cargoHold);
        removedElements++;
    }

    public void removeBattery(Player player, BatteryComponent battery) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if(!phases.get(indexOfPlayer).equals("Defeat")){
            throw new IllegalStateException(player.getNickname() + ", you can't remove the lost cargo now");
        }
        if(!controller.checkBattery(player, battery)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        Smugglers card = (Smugglers) game.getDeck().peek();
        card.removeBatterie(player, battery);
        removedElements++;
    }

    public void endCard(Player player) {
        int indexOfPlayer = game.getPlayerIndex(player);
        if (!phases.get(indexOfPlayer).equals("Defeat") || !phases.get(indexOfPlayer).equals("Victory")) {
            throw new IllegalStateException(player.getNickname() + ", you can't end the card now");
        }
        Smugglers card = (Smugglers) game.getDeck().peek();
        if (phases.get(indexOfPlayer).equals("Defeat")) {
            if ((removedElements != card.getLostCargo())) {
                throw new IllegalStateException(player.getNickname() + ", you didn't removed all cargos");

            }
            phases.pop();
            removedElements = 0;
            currentPlayer++;
        }
        else {
            card.stepBack(indexOfPlayer, game.getRanking());
            phases.pop();
            //fine carta
        }

    }



    public void ready(Player player){}

    public void drawCard(Player player){}

    //Ship Making Phase:
    public void takeComponent(Player player, Component component){}
    public void bookComponent(Player player, Component component){}

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }




    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player, java.util.List<Point> cannon){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    public void landToShip(Player player, boolean land){}

    public void choosePlanet(Player player, int indexOfPlanet){}

    public void goBack(Player player){}
    public void finishAction(Player player) {}
    public void landOnStation(Player player, boolean land){}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}

}



