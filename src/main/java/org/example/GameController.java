package org.example;

import java.awt.Color;
import java.awt.Point;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;

public class GameController {
    public Game game;


    /// CONSTRUCTOR ////////////////////////////////////////////////////////////////////
    public GameController(Game game) {
        this.game = game;
    }

    /// METHODS ////////////////////////////////////////////////////////////////////
    public void activate(Player player, BatteryComponent battery) {game.getCurrState().activate(player, battery);}
    public void addAstronaut(Player player, Cabine cabin) {game.getCurrState().addAstronaut(player, cabin);}
    public void addBattery(Player player, BatteryComponent battery) {game.getCurrState().addBattery(player, battery);}
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {game.getCurrState().addCargos(player, addedCargo);}
    public void addCargo(Player player, Color color, CargoHold cabin) {game.getCurrState().addCargo(player, color, cabin);}
    public void bookComponent(Player player) {game.getCurrState().bookComponent(player);}
    public void chooseCabine(Player player, Cabine cabine){game.getCurrState().chooseCabine(player, cabine);}
    public void chooseCabine(Player player, Cabine cabine, int chosen) {game.getCurrState().chooseCabine(player, cabine, chosen);}
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {game.getCurrState().chooseCabineComponent(player, cabine, astros);}
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {game.getCurrState().chooseCabineComponent(player, chosenCabAndAstros);}
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {game.getCurrState().chooseCargoHoldComponent(player, cargoHolds);}
    public void chooseCargoToAdd(Player player, Color cargo) {game.getCurrState().chooseCargoToAdd(player, cargo);}
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {game.getCurrState().chooseDoubleEngine(player, doubleEngine, batteryComponent);}
    public void chooseEngineComponent(Player player, List<Point> engines) {game.getCurrState().chooseEngineComponent(player, engines);}
    public void choosePlanet(Player player, int indexOfPlanet) {game.getCurrState().choosePlanet(player, indexOfPlanet);}
    public void chooseToAttack(Player player, boolean choice) {game.getCurrState().chooseToAttack(player, choice);}
    public void declareCabines(Player player, List<Point> hitCabin) {game.getCurrState().declareCabines(player, hitCabin);}
    public void declareCannonPower(Player player) {game.getCurrState().declareCannonPower(player);}
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {game.getCurrState().declareDoubleCannon(player, cannonComponent);}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {game.getCurrState().declareDoubleCannon(player, cannon, battery);}
    public void declareEnginePower(Player player, List<Point> engine) {game.getCurrState().declareEnginePower(player, engine);}
    public void deselectDoubleEngine(Player player, DoubleEngine engine){game.getCurrState().deselectDoubleEngine(player, engine);}
    public AdventureCard drawCard(Player player) {return game.getCurrState().drawCard(player);}
    public void leaveComponent(Player player){game.getCurrState().leaveComponent(player);}
    public void pass(Player player) {game.getCurrState().pass(player);}
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {return game.getCurrState().pickDeck(player, deckIndex);}
    public void putComponent(Player player, int x, int y) {game.getCurrState().putComponent(player, x, y);}

    public void ready(Player player) {game.getCurrState().ready(player);}
    public void removeAstronaut(Player player, Cabine cabine) {game.getCurrState().removeAstronaut(player, cabine);}
    public void removeBattery(Player player, BatteryComponent battery) {game.getCurrState().removeBattery(player, battery);}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {game.getCurrState().removeCargo(player, color, cargoHold);}
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {game.getCurrState().removeCargo(player, indexCargo1, cargoHold1, indexCargo2, cargoHold2);}

    public void shiftClockWise90(Player player) {game.getCurrState().shiftClockWise90(player);}
    public void takeBookedComponent(Player player, int index){game.getCurrState().takeBookedComponent(player, index);}
    public void takeComponent(Player player) {game.getCurrState().takeComponent(player);}
    public void throwDices(Player player) {game.getCurrState().throwDices(player);}

    public void completedShip(Player player){}

    public String printShip(Player player) {return game.getCurrState().printShip(player);}

    public String printShipLegend(Player player) {return game.getCurrState().printShipLegend(player);}

    public String printBookedComponent(Player player) {return game.getCurrState().printBookedComponent(player);}

    public String printTookComponent(Player player) {
        return game.getCurrState().printTookComponent(player);
    }

    public String showUncoveredComponent(Player player) {
        return game.getCurrState().printUncoveredComponent(player);
    }

    public String takeUncoveredComponent(Player player, int index) {
        return game.getCurrState().takeUncoveredComponent(player, index);
    }
}