package org.example.States.Pirates;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.List;

import static org.example.EnumerationType.Direction.*;
import static org.example.EnumerationType.Direction.BACK;

public class SmallCannonFireState extends PiratesState{
    Pirates card;
    int currentPlayer;
    CannonFire cannonFire;

    public SmallCannonFireState(Game game, Pirates card, int currentPlayer, CannonFire cannonFire) {
        super(game);
        this.game = game;
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.cannonFire = cannonFire;
    }

    @Override
    public void throwDices(Player player){
        if(!card.checkPlayerCannon(player)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(card.getDices() == 0) {
            card.setDices(1); //tiro dadi
        }
    }

    @Override
    public void pass(Player player){
        if(!card.checkPlayerCannon(player)) {
            throw new IllegalStateException("Not your time to choose");
        }
        int column, line;
        if (cannonFire.getDirection().equals(FRONT)) {
            column = card.getDices();
            for(line = 0; line < 11 && (player.getShip().getComponent(line, column).getId() == -1 || player.getShip().getComponent(line, column).getId() == -2); line++);
            if (line != 11) {
                player.getShip().loseComponent(line, column);
            }
        }
        if (cannonFire.getDirection().equals(RIGHT)) {
            line = card.getDices();
            for(column = 10; column > -1 && (player.getShip().getComponent(line, column).getId() == -1 || player.getShip().getComponent(line, column).getId() == -2); column--);
            if (column != -1) {
                player.getShip().loseComponent(line, column);
            }
        }
        if (cannonFire.getDirection().equals(LEFT)) {
            line = card.getDices();
            for(column = 0; column < 11 && (player.getShip().getComponent(line, column).getId() == -1 || player.getShip().getComponent(line, column).getId() == -2); column++);
            if (column != 11) {
                player.getShip().loseComponent(line, column);
            }
        }
        if (cannonFire.getDirection().equals(BACK)) {
            column = card.getDices();
            for(line = 10; line > -1 && (player.getShip().getComponent(line, column).getId() == -1 || player.getShip().getComponent(line, column).getId() == -2); line--);
            if (line != -1) {
                player.getShip().loseComponent(line, column);
            }
        }
        card.nextPlayerCannon();
    }


    @Override
    public void activate(Player player, BatteryComponent battery) {
        if(!card.checkPlayerCannon(player)) {
            throw new IllegalStateException("Not your time to choose");
        }
        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException("Wrong BatteryComponent");
        }
        boolean hasShield = false;
        List<MutablePair<Component, Point>> listShield = player.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            if (shield.getDir1() == cannonFire.getDirection().getDirection() || shield.getDir2() == cannonFire.getDirection().getDirection()) {
                hasShield = true;
            }
        }
        if (!hasShield) {
            throw new IllegalArgumentException(player.getNickname() + "You don't have a shield in the right direction");
        }
        battery.removeBattery();
        card.nextPlayerCannon();
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }


    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent battery) {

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
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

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
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addCargo(Player player, int indexChosen, CargoHold cargoHold) {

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
    public void endState(Player player) {

    }
}
