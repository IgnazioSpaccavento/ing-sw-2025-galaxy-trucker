package org.example;

import java.awt.Color;
import java.awt.Point;
import java.util.List;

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
    public void activate(Player player, Point coordinates) {game.getCurrState().activate(player, coordinates);}
    public void addAstronaut(Player player, Point component) {game.getCurrState().addAstronaut(player, component);}
    public void addBattery(Player player, BatteryComponent battery) {game.getCurrState().addBattery(player, battery);}
    public void addBattery(Player player, Point component) {game.getCurrState().addBattery(player, component);}
    public void addCargo(Player player, int indexChosen, Point component) {game.getCurrState().addCargo(player, indexChosen, component);}
    public void addCargo(Player player, Color color, Point component) {game.getCurrState().addCargo(player, color, component);}
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {game.getCurrState().addCargos(player, addedCargo);}
    public void bookComponent(Player player, int idComponent) {game.getCurrState().bookComponent(player, idComponent);}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {game.getCurrState().chooseBatteryComponent(player, batteryComponents);}
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {game.getCurrState().chooseBrownAlien(player, chosenCabine);}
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
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {game.getCurrState().declareDoubleCannon(player, cannon, battery);}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, Point component) {game.getCurrState().declareDoubleCannon(player, cannon, component);}
    public void declareEnginePower(Player player, List<Point> engine) {game.getCurrState().declareEnginePower(player, engine);}
    public void declarePurpleAlien(Player player, Cabine cabine) {game.getCurrState().declarePurpleAlien(player, cabine);}
    public void declareSingleCannon(Player player, SingleCannon cannon) {game.getCurrState().declareSingleCannon(player, cannon);}
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, Point component) {game.getCurrState().deselectDoubleCannon(player, cannon, component);}
    public void drawCard(Player player) {game.getCurrState().drawCard(player);}
    public void endCard(Player player) {game.getCurrState().endCard(player);}
    public void endState(Player player) {game.getCurrState().endState(player);}
    public void finishAction(Player player) {game.getCurrState().finishAction(player);}
    public void goBack(Player player) {game.getCurrState().goBack(player);}
    public void land(Player player) {game.getCurrState().land(player);}
    public void landOnStation(Player player, boolean land) {game.getCurrState().landOnStation(player, land);}
    public void landToShip(Player player, boolean land) {game.getCurrState().landToShip(player, land);}
    public void pass(Player player) {game.getCurrState().pass(player);}
    public void pickDeck(Player player, int deckIndex) {game.getCurrState().pickDeck(player, deckIndex);}
    public void putComponent(Player player, int x, int y, int idComponent) {game.getCurrState().putComponent(player, x, y, idComponent);}
    public void ready(Player player) {game.getCurrState().ready(player);}
    public void removeAstronaut(Player player, Cabine cabine) {game.getCurrState().removeAstronaut(player, cabine);}
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {game.getCurrState().removeAstronaut(player, astronaut);}
    public void removeAstronaut(Player player, Point component) {game.getCurrState().removeAstronaut(player, component);}
    public void removeBattery(Player player, BatteryComponent battery) {game.getCurrState().removeBattery(player, battery);}
    public void removeBattery(Player player, Point component) {game.getCurrState().removeBattery(player, component);}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {game.getCurrState().removeCargo(player, color, cargoHold);}
    public void removeCargo(Player player, Color color, Point component) {game.getCurrState().removeCargo(player, color, component);}
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {game.getCurrState().removeCargo(player, indexCargo1, cargoHold1, indexCargo2, cargoHold2);}
    public void selectSmooth(Player player, Point coordinates) {game.getCurrState().selectSmooth(player, coordinates);}
    public void shiftClockWise90(Player player, int idComponent) {game.getCurrState().shiftClockWise90(player, idComponent);}
    public void takeComponent(Player player, int idComponent) {game.getCurrState().takeComponent(player, idComponent);}
    public void throwDices(Player player) {game.getCurrState().throwDices(player);}
    public void uncoverComponent(Player player, int idComponent) {game.getCurrState().uncoverComponent(player, idComponent);}

    public void completedShip(Player player){}
    public void useShield(Player player, Point coordinates){game.getCurrState().activate(player, coordinates);}
}