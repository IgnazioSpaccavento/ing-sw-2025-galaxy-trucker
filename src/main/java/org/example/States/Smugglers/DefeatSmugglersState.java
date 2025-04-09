package org.example.States.Smugglers;

import org.example.AdventureCard.Smugglers;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DefeatSmugglersState extends SmugglersState {
    Smugglers card;
    int lostCargo;
    int removedBatteries = 0;
    List<Color> removedCargos;
    int currentPlayer;

    public DefeatSmugglersState(Game game, Smugglers card, int currentPlayer, int lostCargo) {
        super(game);
        this.card = card;
        this.lostCargo = lostCargo;
        this.currentPlayer = currentPlayer;
        this.removedBatteries = 0;
        this.removedCargos = new ArrayList<>();
    }

    @Override
    public void removeCargo(Player player, Color color, Point component) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        CargoHold cargoHold = (CargoHold) player.getShip().getComponent(component);
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        cargoHold.removeCargo(cargoHold.getNumOfCargoByColor(color));
        removedCargos.add(color);
    }

    @Override
    public void addCargo(Player player, Color color, Point component) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        CargoHold cargoHold = (CargoHold) player.getShip().getComponent(component);
        if (!removedCargos.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargo");
        }
        if(cargoHold.getAvailableSpace() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        cargoHold.addCargo(color);
        removedCargos.remove(color);
    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeBattery(Player player, Point component) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(component);
        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        battery.removeBattery();
        removedBatteries++;
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addBattery(Player player, Point component) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(component);
        if(battery.getAvailability() == battery.getCapacity()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        if (removedBatteries == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't retake a battery that isn't been removed");
        }
        battery.setAvailable(battery.getAvailability()+1);
        removedBatteries--;
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void endState(Player player) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        if ((removedBatteries + removedCargos.size() != lostCargo)) {
            throw new IllegalStateException(player.getNickname() + ", you didn't removed all cargos");
        }
        card.nextPlayer();
    }

    @Override
    public void throwDices(Player player) {

    }

    @Override
    public void addCargo(Player player, int indexChosen, Point component) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {

    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void declareCannonPower(Player player) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, Point component) {

    }

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, Point component) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void endCard(Player player) {

    }

    @Override
    public void finishAction(Player player) {

    }

    @Override
    public void goBack(Player player) {

    }

    @Override
    public void land(Player player) {

    }

    @Override
    public void landOnStation(Player player, boolean land) {

    }

    @Override
    public void landToShip(Player player, boolean land) {

    }

    @Override
    public void pass(Player player) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void ready(Player player) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void removeAstronaut(Player player, Point component) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addAstronaut(Player player, Point component) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }
}
