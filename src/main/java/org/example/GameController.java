package org.example;

import java.awt.Color;
import java.awt.Point;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.Ship.Ship;

import java.util.List;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;

public class GameController {
    public Game game;


    /// CONSTRUCTOR ////////////////////////////////////////////////////////////////////
    public GameController(Game game) {
        this.game = game;
    }

    /// METHODS ////////////////////////////////////////////////////////////////////
    public void addCargo(Player player, int indexChosen, Point component) {game.getCurrState().addCargo(player, indexChosen, component);}
    public void addCargo(Player player, Color color, Point component) {game.getCurrState().addCargo(player, color, component);}

    public void bookComponent(Player player, int idComponent){game.getCurrState().bookComponent(player, idComponent);}


    public void chooseBrownAlien(Player player, Cabine chosenCabine){game.getCurrState().chooseBrownAlien(player, chosenCabine);}
    public void chooseCabine(Player player, Cabine cabine, int chosen){game.getCurrState().chooseCabine(player, cabine, chosen);}
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent){game.getCurrState().chooseDoubleEngine(player, doubleEngine, batteryComponent);}
    //public void chooseToLand(Player player, boolean land){game.getCurrState().chooseToLand(player, land);}
    //public void chooseCargoToAdd(Player player, Color cargo){game.getCurrState().chooseCargoToAdd(player, cargo);}
    public void choosePlanet(Player player, int indexOfPlanet){game.getCurrState().choosePlanet(player, indexOfPlanet);}

    public void chooseToAttack(Player player, boolean choice) {game.getCurrState().chooseToAttack(player, choice);}

    public void drawCard(Player player){game.getCurrState().drawCard(player);}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, Point component) {game.getCurrState().declareDoubleCannon(player, cannon, component);}
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, Point component) {game.getCurrState().deselectDoubleCannon(player, cannon, component);}
    public void declareCannonPower(Player player) {game.getCurrState().declareCannonPower(player);}
    public void declareCabines(Player player, List<Point> hitCabin) {game.getCurrState().declareCabines(player, hitCabin);}

    public void endCard(Player player) {game.getCurrState().endCard(player);}

    public void finishAction(Player player){game.getCurrState().finishAction(player);}

    public void goBack(Player player){game.getCurrState().goBack(player);}

    public void land(Player player){game.getCurrState().land(player);}

    public void pass(Player player){game.getCurrState().pass(player);}
    public void pickDeck(Player player, int deckIndex){game.getCurrState().pickDeck(player, deckIndex);}
    public void putComponent(Player player, int idComponent, int row, int col){game.getCurrState().putComponent(player, row, col, idComponent);}

    public void removeBattery(Player player, Point component){game.getCurrState().removeBattery(player, component);}
    public void addBattery(Player player, Point component){game.getCurrState().addBattery(player, component);}
    public void removeAstronaut(Player player, Point component){game.getCurrState().removeAstronaut(player, component);}
    public void addAstronaut(Player player, Point component){game.getCurrState().addAstronaut(player, component);}
    public void removeCargo(Player player, Color color, Point component) {game.getCurrState().removeCargo(player, color, component);}

    public void shiftClockWise90(Player player, int idComponent){game.getCurrState().shiftClockWise90(player, idComponent);}
    public void selectSmooth(Player player, Point coordinates){game.getCurrState().selectSmooth(player, coordinates);}

    public void takeComponent(Player player, int idComponent){game.getCurrState().takeComponent(player, idComponent);}

    public void uncoverComponent(Player player, int idComponent){game.getCurrState().uncoverComponent(player, idComponent);}

    public void endState(Player player) {game.getCurrState().endState(player);}


    public void completedShip(Player player){}
    public void useShield(Player player, Point coordinates){game.getCurrState().activate(player, coordinates);}

    public void throwDices(Player player){game.getCurrState().throwDices(player);}

}