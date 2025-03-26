package org.example;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.util.List;
import java.awt.*;

//Set of actions that the Player can perform

public abstract class GameState {
    protected GameController controller;
    protected Game game;

    public abstract void drawCard(Player player);

    //Ship Making Phase:
    public abstract void takeComponent(Player player, Component component);
    public abstract void bookComponent(Player player, Component component);
    public abstract void putComponent(Player player, Component component, int x, int y);


    public abstract void declareCabines(Player player, List<Point> hitCabin);
    public abstract void declareCannonPower(Player player, List<Point> cannon);
    public abstract void declareEnginePower(Player player, List<Point> engine);

    public abstract void chooseEngineComponent(Player player, List<Point> engines);

    public abstract void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut);
    public abstract void landToShip(Player player, boolean land);

}
