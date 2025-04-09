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
        assertNotNull(p1.getShip());
        assertInstanceOf(ShipOne.class, p1.getShip());
        assertFalse(p1.getShip() instanceof ShipTwo);

        assertNotNull(p2.getShip());
        assertInstanceOf(ShipTwo.class, p2.getShip());
        assertFalse(p2.getShip() instanceof ShipOne);
    }

    @Test
    void checkColor(){
        assertEquals(p1.getColor(), Color.RED);
        assertEquals(p1.getColor(), p3.getColor());
        assertFalse(p1.getColor().equals(p2.getColor()));
    }

    @Test
    void checkGetNickname(){
        assertEquals("Michele", p1.getNickname());
        assertNotSame("Francesco", p1.getNickname());
        assertEquals("Michele", p1.getNickname());
    }


}