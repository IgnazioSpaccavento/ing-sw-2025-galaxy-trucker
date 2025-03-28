package org.example.States;
import org.example.*;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.List;

public class DrawCardState extends GameState {

    //Da fare
    public void drawCard(Player player){}

    //Ship Making Phase:
    public void takeComponent(Player player, org.example.Components.Component component){}
    public void bookComponent(Player player, org.example.Components.Component component){}
    public void putComponent(Player player, Component component, int x, int y){}


    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player, java.util.List<Point> cannon){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    public void landToShip(Player player, boolean land){}

    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}
}
