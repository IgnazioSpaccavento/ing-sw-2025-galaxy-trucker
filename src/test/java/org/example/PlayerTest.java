package org.example;

import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.*;
import java.beans.Transient;

public class PlayerTest {
    Player p1, p2, p3;

    @BeforeEach
    void setUp(){
        Player p1 = new Player("Michele", Color.RED, 1);
        this.p1 = p1;

        Player p2 = new Player("Ignazio", Color.GREEN, 2);
        this.p2 = p2;

        Player p3 = new Player("Angelo", Color.RED, 1);
        this.p3 = p3;
    }

    @Test
    void checkCredit(){
        assertEquals(0, p1.getCredit());
        p1.setCredit(3);
        assertEquals(3, p1.getCredit());
        p1.setCredit(0);
        assertEquals(0, p1.getCredit());

        assertEquals(0, p2.getCredit());
    }

    @Test
    void checkShip(){
        Ship ship = new ShipOne();
        assertNotNull(p1.getShip());
        assertInstanceOf(ShipOne.class, p1.getShip());
        assertFalse(p1.getShip() instanceof ShipTwo);

        p1.setShip(ship);
        assertEquals(ship, p1.getShip());

        assertNotNull(p2.getShip());
        assertInstanceOf(ShipTwo.class, p2.getShip());
        assertFalse(p2.getShip() instanceof ShipOne);
    }

    @Test
    void checkColor(){
        assertEquals(Color.RED, p1.getColor());
        assertEquals(p1.getColor(), p3.getColor());
        assertNotEquals(p1.getColor(), p2.getColor());
    }

    @Test
    void checkGetNickname(){
        assertEquals("Michele", p1.getNickname());
        assertNotSame("Francesco", p1.getNickname());
        assertEquals("Michele", p1.getNickname());
    }

    @Test
    public void equalsReturnsTrueForSameNickname() {
        Player player1 = new Player("Luca", Color.BLUE, 1);
        Player player2 = new Player("Luca", Color.RED, 2); // stesso nickname, diverso colore/id
        assertEquals(player1, player2);
    }

    @Test
    public void equalsReturnsFalseForDifferentNickname() {
        Player player1 = new Player("Luca", Color.BLUE, 1);
        Player player2 = new Player("Marco", Color.BLUE, 1);
        assertNotEquals(player1, player2);
    }

    @Test
    public void equalsReturnsFalseWhenComparedWithNull() {
        Player player = new Player("Luca", Color.BLUE, 1);
        assertNotEquals(null, player);
    }

    @Test
    public void equalsReturnsFalseWhenComparedWithDifferentObject() {
        Player player = new Player("Luca", Color.BLUE, 1);
        String notAPlayer = "Luca";
        assertNotEquals(notAPlayer, player);
    }

    @Test
    public void equalsReturnsTrueWhenSameReference() {
        Player player = new Player("Luca", Color.BLUE, 1);
        assertEquals(player, player);
    }

    @Test
    public void testThrowDices() {
        Player player = new Player("Luca", Color.BLUE, 1);
        assertTrue(player.throwDices() > 1);
    }
}