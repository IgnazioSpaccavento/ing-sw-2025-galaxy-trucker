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
    public static Game game;

    public GameController(Game game) {
        this.game = game;
    }

    // Performable methods:
    public void drawCard(Player player){game.getCurrState().drawCard(player);}
    public void declareCabines(Player player, List<Point> hitCabin) {
        game.getCurrState().declareCabines(player, hitCabin);
    }
    public void declareCannonPower(Player player) {game.getCurrState().declareCannonPower(player);}
    public void removeBattery(Player player, BatteryComponent battery){game.getCurrState().removeBattery(player, battery);}


    // Open Space State:
    public void chooseSingleEngine(Player player, SingleEngine singleEngine){game.getCurrState().chooseSingleEngine(player, singleEngine);}
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent){game.getCurrState().chooseDoubleEngine(player, doubleEngine, batteryComponent);}
    public void chooseBrownAlien(Player player, Cabine chosenCabine){game.getCurrState().chooseBrownAlien(player, chosenCabine);}

    // Abandoned Station State:
    public void chooseToLand(Player player, boolean land){game.getCurrState().chooseToLand(player, land);}
    public void chooseCabineComponent(Player player, Cabine cabine, int chosen){game.getCurrState().chooseCabineComponent(player, cabine, chosen);}
    public void chooseCargoToAdd(Player player, Color cargo){game.getCurrState().chooseCargoToAdd(player, cargo);}
    public void addCargo(Player player, Color color, CargoHold cargoHold) {game.getCurrState().addCargo(player, color, cargoHold);}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {game.getCurrState().removeCargo(player, color, cargoHold);}

    // Ship Building State:
    public void putComponent(Player player, int idComponent, int row, int col){game.getCurrState().putComponent(player, row, col, idComponent);}
    public void shiftClockWise90(Player player, int idComponent){game.getCurrState().shiftClockWise90(player, idComponent);}
    public void takeComponent(Player player, int idComponent){game.getCurrState().takeComponent(player, idComponent);}
    public void bookComponent(Player player, int idComponent){game.getCurrState().bookComponent(player, idComponent);}
    public void uncoverComponent(Player player, int idComponent){game.getCurrState().uncoverComponent(player, idComponent);}
    public void pickDeck(Player player, int deckIndex){game.getCurrState().pickDeck(player, deckIndex);}

    public void goBack(Player player){game.getCurrState().goBack(player);}
    public void finishAction(Player player){game.getCurrState().finishAction(player);}

    public void completedShip(Player player){}
    public void useShield(Player player, Point coordinates){game.getCurrState().useShield(player, coordinates);}
    public void selectSmooth(Player player, Point coordinates){game.getCurrState().selectSmooth(player, coordinates);}


    public void chooseToAttack(Player player, boolean choice) {game.getCurrState().chooseToAttack(player, choice);}
    public void endCard(Player player) {game.getCurrState().endCard(player);}
    public void declarePurpleAlien(Player player, Cabine cabine) {game.getCurrState().declarePurpleAlien(player, cabine);}

    /*
    public int rollDice(){
    }
     */

}