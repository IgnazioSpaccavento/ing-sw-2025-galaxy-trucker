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
        p1 = new Player("Michele", Color.RED, 1);
        p2 = new Player("Ignazio", Color.GREEN, 2);
        p3 = new Player("Angelo", Color.RED, 1);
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
        assertEquals("ShipOne", p1.getShip().getClass().getSimpleName(), "La ship non è quello corretto.");

        p1.setShip(ship);
        assertEquals(ship, p1.getShip());

        assertNotNull(p2.getShip());
        assertEquals("ShipTwo", p2.getShip().getClass().getSimpleName(), "La ship non è quello corretta.");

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
    void equalsReturnsTrueForSameNickname() {
        Player player1 = new Player("Luca", Color.BLUE, 1);
        Player player2 = new Player("Luca", Color.RED, 2); // stesso nickname, diverso colore/id
        assertEquals(player1, player2);
    }

    @Test
    void equalsReturnsFalseForDifferentNickname() {
        Player player1 = new Player("Luca", Color.BLUE, 1);
        Player player2 = new Player("Marco", Color.BLUE, 1);
        assertNotEquals(player1, player2);
    }

    @Test
    void equalsReturnsFalseWhenComparedWithNull() {
        Player player = new Player("Luca", Color.BLUE, 1);
        assertNotEquals(null, player);
    }

    @Test
    void equalsReturnsFalseWhenComparedWithDifferentObject() {
        Player player = new Player("Luca", Color.BLUE, 1);
        String notAPlayer = "Luca";
        assertNotEquals(notAPlayer, player);
    }

    @Test
    void equalsReturnsTrueWhenSameReference() {
        Player player = new Player("Luca", Color.BLUE, 1);
        assertTrue(player.equals(player));
    }

    @Test
    void equalsReturnsFalseWhenDifferentReference() {
        Player player = new Player("Luca", Color.BLUE, 1);
        Player other = new Player("Battiato", Color.RED, 1);
        assertFalse(player.equals(other));
    }

    @Test
    void testThrowDices() {
        Player player = new Player("Luca", Color.BLUE, 1);
        assertTrue(player.throwDices() > 1);
    }
}