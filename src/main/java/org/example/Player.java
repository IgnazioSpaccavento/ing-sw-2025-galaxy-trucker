package org.example;

import org.example.Components.Cabine;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;
import org.example.States.GameState;

import java.awt.*;
import java.util.List;

public class Player extends GameState {
    private final String nickname;
    private final Color color;
    private int credit;
    Ship ship;
    Boolean leader;

    public Player(String nickname, Color color, int level){
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        this.leader = false;
        if(level == 1){
            this.ship = new ShipOne();
        }else{
            this.ship = new ShipTwo();
        }
    }

    public int getCredit(){return credit;}
    public Color getColor(){return color;}
    public String getNickname(){return this.nickname;}
    public Ship getShip(){return ship;}
    public void setCredit(int credit){
        if(credit<0)
            throw new IllegalArgumentException("Credit can't be negative!");
        this.credit = credit;
    }
    public boolean isLeader(){return this.leader;}


    @Override
    public void drawCard(Game game) {

    }

    @Override
    public void declareCabines(Player player, List<Cabine> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {

    }

    @Override
    public void declareEnginePower() {

    }
}
