package org.example;
import java.awt.Color;
import java.awt.Point;
import java.util.List;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;

//Set of actions that the Player can perform
public abstract class GameState {
    public Game game;

    /// CONSTRUCTOR ////////////////////////////////////////////////////////////
    public GameState(Game game) {
        this.game = game;
    }

    public Game getGame() {return this.game;}

    /// ABSTRACT METHODS //////////////////////////////////////////////////////
    public abstract void activate(Player player, BatteryComponent batteryComponent);
    public abstract void addAstronaut(Player player, Point component);
    public abstract void addBattery(Player player, Point component);
    public abstract void addCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void addCargo(Player player, int indexChosen, Point component);
    public abstract void addCargo(Player player, Color color, Point component);
    public abstract void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo);
    public abstract void addBattery(Player player, BatteryComponent battery);

    public abstract void bookComponent(Player player, int idComponent);

    public abstract void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents);
    public abstract void chooseBrownAlien(Player player, Cabine chosenCabine);
    public abstract void chooseCabine(Player player, Cabine cabine, int chosen);
    public abstract void chooseCabineComponent(Player player, Cabine cabine, int astros);
    public abstract void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros);
    public abstract void chooseCargoHoldComponent(Player player, List<Point> cargoHolds);
    public abstract void chooseCargoToAdd(Player player, Color cargo);
    public abstract void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent);
    public abstract void chooseEngineComponent(Player player, List<Point> engines);
    public abstract void choosePlanet(Player player, int indexOfPlanet);
    public abstract void chooseToAttack(Player player, boolean choice);

    public abstract void declareCabines(Player player, List<Point> hitCabin);
    public abstract void declareCannonPower(Player player);
    public abstract void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery);
    public abstract void declareDoubleCannon(Player player, DoubleCannon cannon, Point component);
    public abstract void declareEnginePower(Player player, List<Point> engine);
    public abstract void declarePurpleAlien(Player player, Cabine cabine);
    public abstract void declareSingleCannon(Player player, SingleCannon cannon);
    public abstract void deselectDoubleCannon(Player player, DoubleCannon cannon, Point component);
    public abstract void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component);
    public abstract void drawCard(Player player);
    public abstract void endCard(Player player);
    public abstract void endState(Player player);
    public abstract void finishAction(Player player);
    public abstract void goBack(Player player);
    public abstract void land(Player player);
    public abstract void landOnStation(Player player, boolean land);
    public abstract void landToShip(Player player, boolean land);
    public abstract void pass(Player player);
    public abstract void pickDeck(Player player, int deckIndex);
    public abstract void putComponent(Player player, int x, int y, int idComponent);
    public abstract void ready(Player player);
    public abstract void removeAstronaut(Player player, Cabine cabine);
    public abstract void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut);
    public abstract void removeAstronaut(Player player, Point component);
    public abstract void removeBattery(Player player, BatteryComponent battery);
    public abstract void removeBattery(Player player, Point component);
    public abstract void removeCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void removeCargo(Player player, Color color, Point component);
    public abstract void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2);
    public abstract void selectSmooth(Player player, Point coordinates);
    public abstract void shiftClockWise90(Player player, int idComponent);
    public abstract void takeComponent(Player player, int idComponent);
    public abstract void throwDices(Player player);
    public abstract void uncoverComponent(Player player, int idComponent);

    /**
     * Checks if the client who performed the action is actually allowed to
     * @param player The player who performed the action
     * @param allowedIndex The player who is actually allowed to perform the action
     * @return true if it is "player"'s turn to perform the action
     */
    public boolean allowedToChoose(Player player, int allowedIndex){
        Player allowedPlayer = this.game.getRanking().get(allowedIndex).getKey();
        return player.equals(allowedPlayer);
    }

}
