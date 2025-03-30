package org.example;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.util.List;
import java.awt.*;

//Set of actions that the Player can perform

public abstract class GameState {
    protected GameController controller;
    protected Game game;

    public GameState(Game game, GameController controller) {
        this.game = game;
        this.controller = controller;
    }

    public GameState() {}

    public abstract void drawCard(Player player);
    public abstract void goBack(Player player);
    public abstract void finishAction(Player player);

    public abstract void choosePlanet(Player player, int indexOfPlanet);
    public abstract void addCargo(Player player, Color color, CargoHold c);

    // Open Space State:
    public abstract void chooseSingleEngine(Player player, SingleEngine singleEngine);
    public abstract void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent);
    public abstract void chooseBrownAlien(Player player, Cabine chosenCabine);

    // Ship Making Phase:
    public abstract void putComponent(Player player, int x, int y, int idComponent);
    public abstract void shiftClockWise90(Player player, int idComponent);
    public abstract void takeComponent(Player player, int idComponent);
    public abstract void bookComponent(Player player, int idComponent);
    public abstract void uncoverComponent(Player player, int idComponent);
    public abstract void pickDeck(Player player, int deckIndex);

    // Meteor Swarm State:
    public abstract void useShield(Player player, Point coordinates);
    public abstract void selectSmooth(Player player, Point coordinates);

    public abstract void declareCabines(Player player, List<Point> hitCabin);
    public abstract void declareCannonPower(Player player, List<Point> cannon);

    public abstract void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo);
    public abstract void chooseCargoToAdd(Player player, Color cargo);
    public abstract void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros);
    public abstract void chooseCargoHoldComponent(Player player, List<Point> cargoHolds);


    public abstract void landOnStation(Player player, boolean land);

    public abstract void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut);
    public abstract void landToShip(Player player, boolean land);

    public abstract void ready(Player player);
    public abstract void declarePurpleAlien(Player player, Cabine cabine);

    public abstract void removeBattery(Player player, BatteryComponent battery);
    public abstract void removeCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void chooseToAttack(Player player, boolean choice);
    public abstract void endCard(Player player);

}
