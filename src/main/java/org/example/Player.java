package org.example;

import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;

import java.awt.*;
import java.util.List;

public class Player{
    // Fields:
    private final String nickname;
    private GameState gameState;
    private final Color color;
    private final Ship ship;
    private int credit;

    // Constructor:
    public Player(String nickname, Color color, int level, GameState gameState) {
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        this.gameState = gameState;
        if(level == 1)
            this.ship = new ShipOne();
        else
            this.ship = new ShipTwo();
    }

    // Trivial Methods:
    public String getNickname(){return nickname;}
    public Color getColor(){return color;}
    public Ship getShip(){return ship;}
    public int getCredit(){return credit;}
    public void setCredit(int credit){this.credit = credit;}

    // State Methods:
    public void drawCard() {gameState.drawCard(this);}
    public void goBack(){gameState.goBack(this);}
    public void finishAction(){gameState.finishAction(this);}
    public void declareCabines(List<Point> hitCabin) {gameState.declareCabines(this, hitCabin);}
    public void declareCannonPower(List<Point> cannon) {gameState.declareCannonPower(this, cannon);}
    public void chooseEngineComponent(List<Point> engine) {gameState.chooseEngineComponent(this, engine);}
    public void chooseBatteryComponent(List<MutablePair<Point, Integer>> batteryComponent){gameState.chooseBatteryComponent(this, batteryComponent);}
    public void chooseCargoToAdd(Color cargo){gameState.chooseCargoToAdd(this, cargo);}
    public void takeComponent(Component component){gameState.takeComponent(this, component);}
    public void bookComponent(Component component){gameState.bookComponent(this, component);}
    public void putComponent(Component component, int row, int col){gameState.putComponent(this, component, row, col);}
    public void landOnStation(boolean land){gameState.landOnStation(this, land);}
    public boolean visitStation(){return false;}
    public void completedShip(){}
    public void pickDeck(){}
    public int rollDice(){return 0;}

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player) {
            Player p = (Player) o;
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
