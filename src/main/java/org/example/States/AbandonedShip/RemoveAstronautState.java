package org.example.States.AbandonedShip;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

public class RemoveAstronautState extends AbandonedShipState {
    int astronautRemoved;
    HashMap<Cabine, Integer> tempAstronauts;

    public RemoveAstronautState(Game game, AbandonedShip card) {
        super(game);
        this.card = card;
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        if(astronautRemoved == card.getNumNeededAstronaut()) {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }
            card.giveCredit(player);
            game.stepBack(player, card.getLostDays());
            card.nextState();
        }else{
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        if(!allowedToChoose(player, playerWhoChoose)){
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
        return "Remove Astronaut";
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }


    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareCannonPower(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {
        throw new IllegalStateException("Wrong State");
    }


    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void endState(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishAction(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void goBack(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void land(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void landOnStation(Player player, boolean land) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void landToShip(Player player, boolean land) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

}
