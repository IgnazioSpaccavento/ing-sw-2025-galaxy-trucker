package org.example.States;
import org.example.*;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.List;

public class DrawCardState extends GameState {

    public DrawCardState() {
        super();
    }

    @Override
    public void drawCard(Player player) {
        if(!(player.equals(game.getRanking().get(0).getKey())))
            System.out.println("Only the leader can draw the card!");

        if(game.getDeck().peek() != null){
            AdventureCard card = game.getDeck().pop();
            card.playCard(game);
        }
    }

    public void ready(Player player){}

    //Ship Making Phase:
    public void takeComponent(Player player, org.example.Components.Component component){}
    public void bookComponent(Player player, org.example.Components.Component component){}
    public void putComponent(Player player, Component component, int x, int y){}

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}

    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    public void landToShip(Player player, boolean land){}

    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    public void declareSingleCannon(Player player, SingleCannon cannon) {}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
    public void declarePurpleAlien(Player player, Cabine cabine) {}
    public void removeBattery(Player player, BatteryComponent battery) {}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
    public void chooseToAttack(Player player, boolean choice) {}
    public void endCard(Player player) {}

    @Override
    public void goBack(Player player) {}

    @Override
    public void finishAction(Player player) {}


    public void landOnStation(Player player, boolean land){}
}
