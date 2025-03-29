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

    public void setCredit(int credit){
        if(credit<0)
            throw new IllegalArgumentException("Credit can't be negative!");
        this.credit = credit;
    }

    public void drawCard() {gameState.drawCard(this);}
    public void declareCabines(List<Point> hitCabin) {
        gameState.declareCabines(this, hitCabin);
    }

    public void chooseEngineComponent(List<Point> engine) {gameState.chooseEngineComponent(this, engine);}


    public void removeBattery(){
    }

    public boolean visitStation() {
        return false;
    }

    public void declareCannonPower() {gameState.declareCannonPower(this);}


    public void takeComponent(Component component){
        gameState.takeComponent(this, component);
    }

    public void bookComponent(Component component){
        gameState.bookComponent(this, component);
    }

    public void putComponent(Component component, int row, int col){
        gameState.putComponent(this, component, row, col);
    }

    public void goBack(){gameState.goBack(this);}
    public void finishAction(){gameState.finishAction(this);}
    public void chooseBatteryComponent(List<MutablePair<Point, Integer>> batteryComponent){gameState.chooseBatteryComponent(this, batteryComponent);}
    public void landOnStation(boolean land){gameState.landOnStation(this, land);}
    public void addCargo(Color color, CargoHold cargoHold) {gameState.addCargo(this, color, cargoHold);}
    public void removeCargo(Color color, CargoHold cargoHold) {gameState.removeCargo(this, color, cargoHold);}
    public void removeBattery(BatteryComponent battery){gameState.removeBattery(this, battery);}
    public void chooseToAttack(boolean choice) {gameState.chooseToAttack(this, choice);}
    public void endCard() {gameState.endCard(this);}
    public void declareSingleCannon(SingleCannon cannon) {gameState.declareSingleCannon(this, cannon);}
    public void declareDoubleCannon(DoubleCannon cannon, BatteryComponent battery) {gameState.declareDoubleCannon(this, cannon, battery);}
    public void declarePurpleAlien(Cabine cabine) {gameState.declarePurpleAlien(this, cabine);}


    //public boolean visitStation(){return false;}

    public void completedShip(){}

    public void pickDeck(){}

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
