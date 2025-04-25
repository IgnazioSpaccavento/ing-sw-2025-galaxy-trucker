package org.example.States.CombatZone.ZoneThree;

import org.example.AdventureCard.AdventureCard;
import java.awt.Color;
import java.awt.Point;
import java.util.List;
import java.util.Random;

import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.CombatZone.CombatZoneState;

public class DefendCannonFireState extends CombatZoneState {

    Player playerWeak;
    List<CannonFire> cannonFireList;
    CannonFire current;
    int dices;

    public DefendCannonFireState(Game game, CombatZone card) {
        super(game, card);
        this.playerWeak = card.getPlayerThree();
        cannonFireList = card.getCannonFire();
        current = cannonFireList.getFirst();
        Random rand = new Random();
        dices = -1;
    }

    @Override
    public String stateToString(){
        return "Defend Cannon Fire";
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        if(!playerWeak.equals(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if(dices == -1){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if(batteryComponent.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + " wrong battery component.");
        }
        if (!hasShield()) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have a shield in the right direction");
        }
        batteryComponent.removeBattery();
        cannonFireList.removeFirst();
        current = cannonFireList.getFirst();
        nextCannonFire();
    }

    @Override
    public void throwDices(Player player){
        if(player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
        }
        Random rand = new Random();
        dices = rand.nextInt(6) + rand.nextInt(6) + 2;
        nextCannonFire();
    }

    private void nextCannonFire() {
        while(current.getDimension() == Dimension.BIG || !hasShield()){
            Point p = getVulnerableComponent(dices, current.getDirection());
            if(p != null && playerWeak.getShip().getComponent(p.x, p.y).getConnectionType(current.getDirection())!= ConnectionType.SMOOTH){
                playerWeak.getShip().loseComponent(p.x, p.y);
            }
            cannonFireList.removeFirst();
            current = cannonFireList.getFirst();
        }
    }

    private Point getVulnerableComponent(int dices, Direction direction) {
        Ship ship = playerWeak.getShip();
        Component[][] shipMatrix = ship.getShipMatrix();

        List<MutablePair<Component, Point>> notPlaceableList = ship.getComponentType(NotPlaceble.class);
        List<MutablePair<Component, Point>> emptyList = ship.getComponentType(Empty.class);

        switch (direction) {
            case FRONT:
                for (int row = 0; row < shipMatrix.length; row++) {
                    if (dices >= 0 && dices < shipMatrix[row].length) {
                        Point currentPoint = new Point(row, dices);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case BACK:
                for (int row = shipMatrix.length - 1; row >= 0; row--) {
                    if (dices >= 0 && dices < shipMatrix[row].length) {
                        Point currentPoint = new Point(row, dices);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case LEFT:
                if (dices >= 0 && dices < shipMatrix.length) {
                    for (int col = 0; col < shipMatrix[dices].length; col++) {
                        Point currentPoint = new Point(dices, col);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;

            case RIGHT:
                if (dices >= 0 && dices < shipMatrix.length) {
                    for (int col = shipMatrix[dices].length - 1; col >= 0; col--) {
                        Point currentPoint = new Point(dices, col);
                        boolean isAComponent = isEmptyOrIsNotPlaceable(currentPoint, notPlaceableList, emptyList);
                        if (isAComponent) {
                            return currentPoint;
                        }
                    }
                }
                break;
        }
        return null;
    }

    private boolean isEmptyOrIsNotPlaceable(Point currentPoint, List<MutablePair<Component, Point>> notPlaceableList, List<MutablePair<Component, Point>> emptyList) {
        boolean isAComponent = false;
        Component component = playerWeak.getShip().getComponent(currentPoint.x, currentPoint.y);
        if (component == null) {
            return false;
        }

        for (MutablePair<Component, Point> pair : notPlaceableList) {
            if (pair.getValue().equals(currentPoint)) {
                isAComponent = true;
                break;
            }
        }

        if (!isAComponent) {
            for (MutablePair<Component, Point> pair : emptyList) {
                if (pair.getValue().equals(currentPoint)) {
                    isAComponent = true;
                    break;
                }
            }
        }
        return isAComponent;
    }

    private boolean hasShield() {
        boolean res = false;
        List<MutablePair<Component, Point>> listShield = playerWeak.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            if (shield.getDir1() == current.getDirection().getDirection() || shield.getDir2() == current.getDirection().getDirection()) {
                res = true;
            }
        }
        return res;
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void bookComponent(Player player) {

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
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void endState(Player player) {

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
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {

    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong state!");
    }

    @Override
    public void putComponent(Player player, int x, int y) {

    }

    @Override
    public void ready(Player player) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void shiftClockWise90(Player player) {

    }

    @Override
    public void takeComponent(Player player) {

    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

}
