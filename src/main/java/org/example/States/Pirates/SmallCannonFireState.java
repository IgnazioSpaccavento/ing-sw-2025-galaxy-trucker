package org.example.States.Pirates;

import org.example.AdventureCard.AdventureCard;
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
    public String stateToString(){
        return "Small Cannon Fire";
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishAction(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void goBack(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void land(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void landOnStation(Player player, boolean land) {throw new IllegalStateException("Wrong State");}

    @Override
    public void landToShip(Player player, boolean land) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void ready(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void endState(Player player) {throw new IllegalStateException("Wrong State");}
}
