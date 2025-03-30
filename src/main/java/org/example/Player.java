package org.example;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;

import java.awt.*;
import java.util.List;

public class Player{
    private final String nickname;
    private final Color color;
    private int credit;
    private Ship ship;

    private GameState gameState;

    // Constructor:
    public Player(String nickname, Color color, int level, GameState gameState) {
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        if(level == 1){
            this.ship = new ShipOne();
        }else{
            this.ship = new ShipTwo();
        }
        this.gameState = gameState;
    }

    // Getters
    public int getCredit(){
        return credit;
    }
    public Color getColor(){
        return color;
    }
    public String getNickname(){
        return this.nickname;
    }
    public Ship getShip(){
        return ship;
    }

    // Setters:
    public void setCredit(int credit){this.credit = credit;}

    // Performable methods:
    public void drawCard() {gameState.drawCard(this);}
    public void declareCabines(List<Point> hitCabin) {
        gameState.declareCabines(this, hitCabin);
    }
    public void declareCannonPower() {gameState.declareCannonPower(this);}
    public void removeBattery(){}


    // Open Space State:
    public void chooseSingleEngine(SingleEngine singleEngine){gameState.chooseSingleEngine(this, singleEngine);}
    public void chooseDoubleEngine(DoubleEngine doubleEngine, BatteryComponent batteryComponent){gameState.chooseDoubleEngine(this, doubleEngine, batteryComponent);}
    public void chooseBrownAlien(Cabine chosenCabine){gameState.chooseBrownAlien(this, chosenCabine);}

    // Abandoned Station State:
    public void chooseToLand(boolean land){gameState.chooseToLand(this, land);}
    public void chooseCabineComponent(Cabine cabine, int chosen){gameState.chooseCabineComponent(this, cabine, chosen);}
    public void chooseCargoToAdd(Color cargo){gameState.chooseCargoToAdd(this, cargo);}
    public void addCargo(Color color, CargoHold cargoHold) {gameState.addCargo(this, color, cargoHold);}
    public void removeCargo(Color color, CargoHold cargoHold) {gameState.removeCargo(this, color, cargoHold);}

    // Ship Building State:
    public void putComponent(int idComponent, int row, int col){gameState.putComponent(this, row, col, idComponent);}
    public void shiftClockWise90(int idComponent){gameState.shiftClockWise90(this, idComponent);}
    public void takeComponent(int idComponent){gameState.takeComponent(this, idComponent);}
    public void bookComponent(int idComponent){gameState.bookComponent(this, idComponent);}
    public void uncoverComponent(int idComponent){gameState.uncoverComponent(this, idComponent);}
    public void pickDeck(int deckIndex){gameState.pickDeck(this, deckIndex);}

    public void goBack(){gameState.goBack(this);}
    public void finishAction(){gameState.finishAction(this);}

    public void completedShip(){}
    public void useShield(Point coordinates){gameState.useShield(this, coordinates);}
    public void selectSmooth(Point coordinates){gameState.selectSmooth(this, coordinates);}


    public void removeBattery(BatteryComponent battery){gameState.removeBattery(this, battery);}
    public void chooseToAttack(boolean choice) {gameState.chooseToAttack(this, choice);}
    public void endCard() {gameState.endCard(this);}
    public void declarePurpleAlien(Cabine cabine) {gameState.declarePurpleAlien(this, cabine);}

    /*
    public int rollDice(){
    }
     */

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player) {
            Player p = (Player) o;
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
