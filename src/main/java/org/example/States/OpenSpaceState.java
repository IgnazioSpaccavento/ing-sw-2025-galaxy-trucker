package org.example.States;

import org.example.Components.*;
import org.example.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.lang.module.ModuleDescriptor;
import java.util.ArrayList;
import java.util.List;
import java.util.*;
import java.awt.*;
import java.util.ArrayList;

public class OpenSpaceState extends GameState{
    private List<Player> readyPlayers;
    private List<Integer> enginePower;

    public OpenSpaceState(){
        int size = game.getRanking().size();
        readyPlayers = new ArrayList<>();
        enginePower = new ArrayList<>();
    }

    @Override
    public void ready(Player player){
        int playerIndex = game.getPlayerIndex(player);
        readyPlayers.add(playerIndex, player);
        if(readyPlayers.size() == game.getRanking().size())
            for(int i = 0; i < readyPlayers.size(); i++)
                game.stepForward(readyPlayers.get(i), enginePower.get(i));

        game.setNewGameState(new DrawCardState());
    }

    // Implemented Methods:
    @Override
    public void chooseSingleEngine(Player player, SingleEngine engine) {
        int playerIndex = game.getPlayerIndex(player);
        int newPower = enginePower.get(playerIndex) + 1;
        enginePower.set(playerIndex, newPower);
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent battery) {
        int playerIndex = game.getPlayerIndex(player);
        if(controller.checkBattery(battery)){
            battery.removeBattery();
            int newPower = enginePower.get(playerIndex) + 2;
            enginePower.set(playerIndex, newPower);
        }
        else System.out.println("You don't have enough batteries!");
    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {
        int playerIndex = game.getPlayerIndex(player);
        int newPower = enginePower.get(playerIndex) + 2;
        enginePower.set(playerIndex, newPower);
    }



    @Override
    public void goBack(Player player) {}
    @Override
    public void finishAction(Player player) {}
    @Override
    public void drawCard(Player player){}
    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {}
    @Override
    public void shiftClockWise90(Player player, int idComponent) {}

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void useShield(Player player, Point coordinates) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {}
    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {}
    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {}
    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {}
    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {}
    @Override
    public void landOnStation(Player player, boolean land) {}
    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    @Override
    public void landToShip(Player player, boolean land){}
    @Override
    public void choosePlanet(Player player, int indexOfPlanet){}
    @Override
    public void addCargo(Player player, Color color, CargoHold c){}
    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {}
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {}
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
    @Override
    public void chooseToAttack(Player player, boolean choice) {}
    @Override
    public void endCard(Player player) {}
}
