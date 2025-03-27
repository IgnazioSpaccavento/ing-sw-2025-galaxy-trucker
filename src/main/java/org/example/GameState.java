package org.example;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.util.List;
import java.awt.*;

//Set of actions that the Player can perform

public abstract class GameState {
    protected GameController gameController;
    protected Game game;

    public abstract void drawCard(Player player);
    public abstract void goBack(Player player);
    public abstract void finishAction(Player player);

    //Ship Making Phase:
    public abstract void takeComponent(Player player, Component component);
    public abstract void bookComponent(Player player, Component component);
    public abstract void putComponent(Player player, Component component, int x, int y);


    public abstract void declareCabines(Player player, List<Point> hitCabin);
    public abstract void declareCannonPower(Player player, List<Point> cannon);
    public abstract void chooseEngineComponent(Player player, List<Point> engines);
    public abstract void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents);
    public abstract void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo);
    public abstract void chooseCargoToAdd(Player player, Color cargo);
    public abstract void chooseCargoHoldComponent(Player player, List<Point> cargoHolds);
    public abstract void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstro);
    public abstract void landOnStation(Player player, boolean land);

}
