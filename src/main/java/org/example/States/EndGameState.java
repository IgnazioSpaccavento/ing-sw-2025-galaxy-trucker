package org.example.States;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class EndGameState extends GameState {

    public EndGameState(Game game, GameController controller) {
        super(game, controller);
    }

    public void drawCard(Player player){}

    //Ship Making Phase:
    public void takeComponent(Player player, Component component){}
    public void bookComponent(Player player, Component component){}
    public void putComponent(Player player, Component component, int x, int y){}


    public void declareCabines(Player player, java.util.List<Point> hitCabin){}

    @Override
    public void declareCannonPower(Player player) {

    }

    public void declareCannonPower(Player player, java.util.List<Point> cannon){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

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

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, Cabine cabine){}
    public void landToShip(Player player, boolean land){}

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void endCard(Player player) {

    }

    @Override
    public void ready(Player player) {

    }

    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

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
    public void goBack(Player player) {}

    @Override
    public void finishAction(Player player) {}

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
    public void landOnStation(Player player, boolean land){}

    @Override
    public void useShield(Player player, Point coordinates) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }
}
