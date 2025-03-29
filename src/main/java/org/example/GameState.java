package org.example;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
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

    //va scritto qualcosa?
    public GameState() {

    }

    public abstract void drawCard(Player player);

    public abstract void choosePlanet(Player player, int indexOfPlanet);
    public abstract void addCargo(Player player, Color color, CargoHold c);

    //Ship Making Phase:
    public abstract void takeComponent(Player player, Component component);
    public abstract void bookComponent(Player player, Component component);
    public abstract void putComponent(Player player, Component component, int x, int y);


    public abstract void declareCabines(Player player, List<Point> hitCabin);
    public abstract void declareCannonPower(Player player, List<Point> cannon, List<MutablePair<Point, Integer>> batteries);
    public abstract void declareEnginePower(Player player, List<Point> engine);

    public abstract void chooseEngineComponent(Player player, List<Point> engines);

    public abstract void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut);
    public abstract void landToShip(Player player, boolean land);

    public abstract void removeBattery(Player player, BatteryComponent battery);
    public abstract void removeCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void chooseToAttack(Player player, boolean choice);
    public abstract void endCard(Player player);

}
