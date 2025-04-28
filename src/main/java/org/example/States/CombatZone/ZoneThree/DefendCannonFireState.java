package org.example.States.CombatZone.ZoneThree;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import java.util.Random;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension;
import org.example.Game;
import org.example.Player;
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
        batteryComponent.removeBattery();
        cannonFireList.removeFirst();
        if(cannonFireList.isEmpty()){
            card.nextState();
        }else{
            current = cannonFireList.getFirst();
        }
        dices = -1;
    }

    @Override
    public void throwDices(Player player){
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
        }
        if(cannonFireList.isEmpty()) {
            throw new IllegalStateException("No more cannon fires to defend against.");
        }
        dices = playerWeak.throwDices();
        nextCannonFire();
    }

    private void nextCannonFire() {
        while(current.getDimension() == Dimension.BIG || !hasShield()){
            Point p = playerWeak.getShip().getVulnerableComponent(dices, current.getDirection());
            if(p != null){
                if(playerWeak.getShip().getComponent(p.x, p.y).getConnectionType(current.getDirection())!= ConnectionType.SMOOTH || current.getDimension() == Dimension.BIG){
                    playerWeak.getShip().loseComponent(p.x, p.y);
                }
            }
            cannonFireList.removeFirst();
            if(cannonFireList.isEmpty()){
                card.nextState();
            }else{
                current = cannonFireList.getFirst();
            }
        }
        dices = -1;
    }

    private boolean hasShield() {
        boolean res = false;
        List<MutablePair<Component, Point>> listShield = playerWeak.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            int cannonFireDir = current.getDirection().getDirection();
            if (shield.getDir1() == cannonFireDir || shield.getDir2() == cannonFireDir) {
                res = true;
                break;
            }
        }
        return res;
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }


    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareCannonPower(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void endState(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishAction(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void goBack(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void land(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void landOnStation(Player player, boolean land) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void landToShip(Player player, boolean land) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void ready(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }


}
