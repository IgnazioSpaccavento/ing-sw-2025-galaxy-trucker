package org.example.States.Planets;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

public class PlanetCargo extends PlanetsState{
    List<Player> readyPlayer;

    public PlanetCargo(Game game, Planets card) {
        super(game, card);
        this.readyPlayer = new ArrayList<>();
        this.card = card;
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        List<MutablePair<Component, Point>> cargoInShip = player.getShip().getComponentType(CargoHold.class);

        boolean cargoHoldPresente = cargoInShip.stream()
                .map(pair -> pair.getKey())
                .anyMatch(component -> component == cargoHold);

        if (!cargoHoldPresente) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is not in your ship.");
        }

        if (!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you must choose a planet first.");
        }

        HashMap<Color, Integer> cargo = card.getCargoPlanet().get(choices.get(player));

        if (!cargo.containsKey(color) || cargo.get(color) <= 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have " + color + " cargo available.");
        }

        if (cargoHold.getAvailableSpace() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is full");
        }

        if(!cargoHold.getSpecial() && color.equals(Color.RED)) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is not special");
        }

        cargo.put(color, cargo.get(color) - 1);
        cargoHold.addCargo(color);
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!cargoHold.getCargo().contains(color)){
            throw new IllegalArgumentException(player.getNickname() + ", you don't have " + color + " cargo in that cargo hold.");
        }
        cargoHold.removeCargo(color);
        HashMap<Color, Integer> cargo = card.getCargoPlanet().get(choices.get(player));
        cargo.put(color, cargo.get(color) + 1);
    }

    @Override
    public void ready(Player player) {
        if(readyPlayer.contains(player)){
            throw new IllegalArgumentException(player.getNickname() + " you have already press ready.");
        }
        readyPlayer.add(player);
        if(readyPlayer.size() == choices.size()){
            card.nextState();
        }
    }

    @Override
    public void activate(Player player, BatteryComponent battery) {

    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }

    @Override
    public void addCargo(Player player, int indexChosen, CargoHold cargoHold) {

    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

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
    public void drawCard(Player player) {

    }

    @Override
    public void endCard(Player player) {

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
    public void pass(Player player) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void throwDices(Player player) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }
}

