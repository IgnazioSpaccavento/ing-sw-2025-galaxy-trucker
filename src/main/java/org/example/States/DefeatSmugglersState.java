package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class DefeatSmugglersState extends GameState {
    AdventureCard card;
    int lostCargo;
    int removedElements = 0;

    public DefeatSmugglersState(Game game, AdventureCard card, int lostCargo) {
        super(game);
        this.card = card;
        this.lostCargo = lostCargo;
    }

    @Override
    public void removeCargo(Player player, Color color, Point component) {
        //controllo giocatore
        CargoHold cargoHold = (CargoHold) player.getShip().getComponent(component.x, component.y);
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        cargoHold.removeCargo(cargoHold.getNumOfCargoByColor(color));
        removedElements++;
    }

    @Override
    public void removeBattery(Player player, Point component) {
        //controllo giocatore
        BatteryComponent battery = (BatteryComponent) player.getShip().getComponent(component.x, component.y);
        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        battery.removeBattery();
        removedElements++;
    }

    @Override
    public void endState(Player player) {
        //controllo giocatore
        if ((removedElements != lostCargo)) {
            throw new IllegalStateException(player.getNickname() + ", you didn't removed all cargos");
        }
        //giocatore successivo
    }


    @Override
    public void addCargo(Player player, int indexChosen, Point component) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {

    }

    @Override
    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {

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
    public void declareEnginePower(Player player, List<Point> engine) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, Point component) {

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
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void removeAstronaut(Player player, Point component) {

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

    @Override
    public void useShield(Player player, Point coordinates) {

    }
}
