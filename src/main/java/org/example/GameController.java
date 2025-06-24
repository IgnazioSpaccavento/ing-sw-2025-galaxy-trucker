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
    public void addCargo(Player player, Color color, CargoHold cabin) {game.getCurrState().addCargo(player, color, cabin);}
    public void bookComponent(Player player) {game.getCurrState().bookComponent(player);}
    public void chooseCabine(Player player, Cabine cabine){game.getCurrState().chooseCabine(player, cabine);}
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {game.getCurrState().chooseDoubleEngine(player, doubleEngine);}
    public void choosePlanet(Player player, int indexOfPlanet) {game.getCurrState().choosePlanet(player, indexOfPlanet);}
    public  void choosePartShip(Player player, int choice) {game.getCurrState().choosePartShip(player, choice);};
    public void chooseToAttack(Player player, boolean choice) {game.getCurrState().chooseToAttack(player, choice);}
    public void chooseBattery(Player player, BatteryComponent battery) {game.getCurrState().chooseBattery(player, battery);}
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {game.getCurrState().declareDoubleCannon(player, cannonComponent);}
    public AdventureCard drawCard(Player player) {return game.getCurrState().drawCard(player);}
    public void finishShip(Player player, int position) {game.getCurrState().finishShip(player, position);}
    public void leaveComponent(Player player) {game.getCurrState().leaveComponent(player);}
    public void leaveDeck(Player player) {game.getCurrState().leaveDeck(player);}
    public void pass(Player player) {game.getCurrState().pass(player);}
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {return game.getCurrState().pickDeck(player, deckIndex);}
    public void putComponent(Player player, int x, int y) {game.getCurrState().putComponent(player, x, y);}
    public void ready(Player player) {game.getCurrState().ready(player);}
    public void removeAstronaut(Player player, Cabine cabine) {game.getCurrState().removeAstronaut(player, cabine);}
    public void removeBattery(Player player, BatteryComponent battery) {game.getCurrState().removeBattery(player, battery);}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {game.getCurrState().removeCargo(player, color, cargoHold);}
    public void removeComponent(Player player, int x, int y) {game.getCurrState().removeComponent(player, x, y);}
    public void shiftClockWise90(Player player) {game.getCurrState().shiftClockWise90(player);}
    public void takeBookedComponent(Player player, int index){game.getCurrState().takeBookedComponent(player, index);}
    public void takeComponent(Player player) {game.getCurrState().takeComponent(player);}
    public void throwDices(Player player) {game.getCurrState().throwDices(player);}
    public void throwComponent(Player player) {game.getCurrState().throwComponent(player);}
    public String takeUncoveredComponent(Player player, int index) {return game.getCurrState().takeUncoveredComponent(player, index);}
    public void viewShip(Player player, String targetPlayer) {game.getCurrState().viewShip(player, targetPlayer);}
    public void hideEnemyShip(Player player) {game.getCurrState().hideEnemyShip(player);}
}