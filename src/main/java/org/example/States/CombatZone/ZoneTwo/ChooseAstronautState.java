package org.example.States.CombatZone.ZoneTwo;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ChooseAstronautState extends CombatZoneState {
    Player playerWeak;
    Integer astronautRemoved;
    HashMap<Cabine, Integer> tempAstronauts;

    public ChooseAstronautState(Game game, CombatZone card) {
        super(game, card);
        playerWeak = card.getPlayerTwo();
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    @Override
    public void ready(Player player) {
        if(!playerWeak.equals(player)) {
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        if(astronautRemoved.equals(card.getNumZoneTwo())) {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }
            card.nextState();
        }else{
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        if(!playerWeak.equals(player)) {
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        if (!tempAstronauts.containsKey(cabine)) {
            tempAstronauts.put(cabine, 0);
        }
        if(cabine.getNumAstronauts() == tempAstronauts.get(cabine)) {
            astronautRemoved -= tempAstronauts.get(cabine);
            tempAstronauts.put(cabine, 0);
        }else{
            astronautRemoved++;
            tempAstronauts.put(cabine, tempAstronauts.get(cabine) + 1);
        }
    }

    @Override
    public String stateToString(){
        return "Choose Astronaut";
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void bookComponent(Player player) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {

    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }


    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void endState(Player player) {

    }

    @Override
    public void finishAction(Player player) {

    }

    @Override
    public void goBack(Player player) {

    }

    @Override
    public void land(Player player) {

    }

    @Override
    public void landOnStation(Player player, boolean land) {

    }

    @Override
    public void landToShip(Player player, boolean land) {

    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {

    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong state!");
    }

    @Override
    public void putComponent(Player player, int x, int y) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void shiftClockWise90(Player player) {

    }

    @Override
    public void takeComponent(Player player) {

    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {

    }

}
