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

//Set of actions that the Player can perform
public abstract class GameState {
    public Game game;

    /// CONSTRUCTOR ////////////////////////////////////////////////////////////
    public GameState(Game game) {
        this.game = game;
    }

    public String getAvailableCommands() {
        String commands = "";

        commands += "  quit                   - Exit the game\n";
        commands += "  state                  - Shows the current game status\n";
        commands += "  chat                   - Send a message to the chat\n";
        commands += "  print ship             - Display a visualization of your ship\n";
        commands += "  print ship legend      - Show components legend\n";

        return commands;
    }

    public Game getGame() {return this.game;}

    /// ABSTRACT METHODS //////////////////////////////////////////////////////
    public abstract String stateToString();

    public abstract void activate(Player player, BatteryComponent batteryComponent);
    public abstract void addAstronaut(Player player, Cabine cabin);
    public abstract void addBattery(Player player, BatteryComponent batteryComponent);
    public abstract void addCargo(Player player, Color color);
    public abstract void addCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo);

    public abstract void bookComponent(Player player);

    public abstract void chooseCabine(Player player, Cabine cabine);
    public abstract void chooseCabine(Player player, Cabine cabine, int chosen);
    public abstract void chooseCabineComponent(Player player, Cabine cabine, int astros);
    public abstract void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros);
    public abstract void chooseCargoHoldComponent(Player player, List<Point> cargoHolds);
    public abstract void chooseCargoToAdd(Player player, Color cargo);
    public abstract void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent);
    public abstract void chooseEngineComponent(Player player, List<Point> engines);
    public abstract void choosePlanet(Player player, int indexOfPlanet);
    public abstract void chooseToAttack(Player player, boolean choice);

    public abstract void declareCabines(Player player, List<Point> hitCabin);
    public abstract void declareCannonPower(Player player);
    public abstract void declareDoubleCannon(Player player, DoubleCannon cannon);
    public abstract void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery);
    public abstract void declareEnginePower(Player player, List<Point> engine);
    public abstract void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery);
    public abstract void deselectDoubleEngine(Player player, DoubleEngine engineComponent);
    public abstract void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component);
    public abstract AdventureCard drawCard(Player player);
    public abstract void leaveComponent(Player player);
    public abstract void pass(Player player);
    public abstract List<AdventureCard> pickDeck(Player player, int deckIndex);
    public abstract void putComponent(Player player, int x, int y);
    public abstract void ready(Player player);
    public abstract void removeAstronaut(Player player, Cabine cabine);
    public abstract void removeBattery(Player player, BatteryComponent battery);
    public abstract void removeCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2);
    public abstract void shiftClockWise90(Player player);
    public abstract void takeComponent(Player player);
    public abstract void takeBookedComponent(Player player, int index);
    public abstract void throwDices(Player player);


    public boolean allowedToChoose(Player player, int allowedIndex){return game.getPlayerIndex(player) == allowedIndex;}

    public String printShip(Player player) {
        return player.getShip().printShip();
    }

    public String printShipLegend(Player player) {
        return player.getShip().printShipLegend();
    }

    public abstract String printBookedComponent(Player player);

    public abstract String printTookComponent(Player player);

    public abstract String printUncoveredComponent(Player player);

    public abstract String takeUncoveredComponent(Player player, int index);
}
