package org.example;

import org.example.Components.*;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;

import java.awt.*;
import java.io.Serializable;
import java.util.List;
import java.util.Random;

public class Player implements Serializable {
    private final String nickname;
    private final Color color;
    private int credit;
    private Ship ship;

    // Constructor:
    public Player(String nickname, Color color, int level) {
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        if(level == 1){
            this.ship = new ShipOne();
        }else{
            this.ship = new ShipTwo();
        }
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
    public void setShip(Ship ship){this.ship = ship;} //per i test

    public int throwDices(){
        Random rand = new Random();
        return rand.nextInt(6) + rand.nextInt(6) + 2;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player p) {
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
