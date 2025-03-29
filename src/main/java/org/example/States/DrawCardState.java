package org.example.States;
import org.example.*;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Components.CargoHold;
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

    //Ship Making Phase:
    public void takeComponent(Player player, org.example.Components.Component component){}
    public void bookComponent(Player player, org.example.Components.Component component){}

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
    public void declareCabines(Player player, List<Point> hitCabin){}
    public void declareCannonPower(Player player, List<Point> cannon){}
    public void declareEnginePower(Player player, List<Point> engine){}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    public void chooseEngineComponent(Player player, List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    public void landToShip(Player player, boolean land){}

    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    @Override
    public void goBack(Player player) {}

    @Override
    public void finishAction(Player player) {}


    public void landOnStation(Player player, boolean land){}
}
