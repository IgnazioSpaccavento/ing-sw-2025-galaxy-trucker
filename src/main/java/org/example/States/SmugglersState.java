package org.example.States;

import org.example.AdventureCard.Smugglers;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.Point;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;


public class SmugglersState extends GameState {

    public void drawCard(Player player){}

    //Ship Making Phase:
    public void takeComponent(Player player, Component component){}
    public void bookComponent(Player player, Component component){}
    public void putComponent(Player player, Component component, int x, int y){}


    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player, java.util.List<Point> cannon){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    public void landToShip(Player player, boolean land){}

    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    public void goBack(Player player){}
    public void finishAction(Player player) {}
    public void landOnStation(Player player, boolean land){}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}

}


