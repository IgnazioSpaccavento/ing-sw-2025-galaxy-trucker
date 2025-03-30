package org.example;

import org.example.AdventureCard.AdventureCard;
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
    public void declareCannonPower(List<Point> cannon) {
        gameState.declareCannonPower(this, cannon);
    }
    public void chooseEngineComponent(List<Point> engine) {gameState.chooseEngineComponent(this, engine);}


    public void removeBattery(){
    }

    public boolean visitStation(){
        return false;
    }

    // ShipBuildingState:
    public void putComponent(int idComponent, int row, int col){gameState.putComponent(this, row, col, idComponent);}
    public void shiftClockWise90(int idComponent){gameState.shiftClockWise90(this, idComponent);}
    public void takeComponent(int idComponent){gameState.takeComponent(this, idComponent);}
    public void bookComponent(int idComponent){gameState.bookComponent(this, idComponent);}
    public void uncoverComponent(int idComponent){gameState.uncoverComponent(this, idComponent);}
    public void pickDeck(int deckIndex){gameState.pickDeck(this, deckIndex);}

    public void goBack(){gameState.goBack(this);}
    public void finishAction(){gameState.finishAction(this);}
    public void chooseCargoHoldComponent(List<Point> cargoHolds){gameState.chooseCargoHoldComponent(this, cargoHolds);}
    public void chooseBatteryComponent(List<MutablePair<Point, Integer>> batteryComponent){gameState.chooseBatteryComponent(this, batteryComponent);}
    public void landOnStation(boolean land){gameState.landOnStation(this, land);}
    public void completedShip(){}

    // MeteorSwarmState:
    public void useShield(Point coordinates){gameState.useShield(this, coordinates);}
    public void selectSmooth(Point coordinates){gameState.selectSmooth(this, coordinates);}

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player) {
            Player p = (Player) o;
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
