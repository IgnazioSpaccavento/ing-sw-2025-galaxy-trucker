package org.example;

import java.awt.Color;
import java.io.Serializable;
import java.util.Random;

import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;

/**
 * Represents a player in the game, holding information such as nickname, color, credits, and ship.
 * Provides methods for accessing and modifying player attributes, as well as dice rolling and equality checks.
 */
public class Player implements Serializable {
    /**
     * The player's nickname (unique identifier).
     */
    private final String nickname;
    /**
     * The player's color.
     */
    private final Color color;
    /**
     * The player's current credit (score).
     */
    private int credit;
    /**
     * The player's ship.
     */
    private Ship ship;

    /**
     * Constructs a Player with the given nickname, color, and level.
     *
     * @param nickname the player's nickname
     * @param color    the player's color
     * @param level    the game level (determines ship type)
     */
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

    /**
     * Returns the player's current credit (score).
     *
     * @return the player's credit
     */
    public int getCredit(){
        return credit;
    }

    /**
     * Returns the player's color.
     *
     * @return the player's color
     */
    public Color getColor(){
        return color;
    }

    /**
     * Returns the player's nickname.
     *
     * @return the player's nickname
     */
    public String getNickname(){
        return this.nickname;
    }

    /**
     * Returns the player's ship.
     *
     * @return the player's ship
     */
    public Ship getShip(){
        return ship;
    }

    /**
     * Sets the player's credit (score).
     *
     * @param credit the new credit value
     */
    public void setCredit(int credit){this.credit = credit;}

    /**
     * Sets the player's ship.
     *
     * @param ship the new ship
     */
    public void setShip(Ship ship){this.ship = ship;}

    /**
     * Simulates throwing two six-sided dice and returns the result (2-12).
     *
     * @return the sum of two dice rolls (2-12)
     */
    public int throwDices(){
        Random rand = new Random();
        return rand.nextInt(6) + rand.nextInt(6) + 2;
    }
    
    /**
     * Checks if this player is equal to another object based on nickname.
     *
     * @param o the object to compare
     * @return true if the object is a Player with the same nickname, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o instanceof Player p) {
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
