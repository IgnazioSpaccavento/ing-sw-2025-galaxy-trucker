package org.example.Ship;

import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.junit.jupiter.api.Assertions.*;

class ShipTwoTest {
    private ShipTwo ship;

    @BeforeEach
    void setup(){
        ship = new ShipTwo();
    }

    @Test
    void testPutComponent(){
        Component singleCannon = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, SMOOTH, 12);
        Component doubleCannon = new DoubleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, SMOOTH, 13);

        ship.putComponent(8, 9, singleCannon);
        ship.putComponent(8, 8, doubleCannon);

        java.util.List<MutablePair<Component, Point>> listSingleCannons = ship.getComponentType(SingleCannon.class);
        List<MutablePair<Component, Point>> listDoubleCannons = ship.getComponentType(DoubleCannon.class);

        MutablePair<Component, Point> expectedSingle = new MutablePair<>(singleCannon, new Point(8, 9));
        MutablePair<Component, Point> expectedDouble = new MutablePair<>(doubleCannon, new Point(8, 8));

        assertEquals("SingleCannon", ship.getComponent(8, 9).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals(singleCannon, ship.getComponent(8, 9));
        assertTrue(listSingleCannons.contains(expectedSingle));
        assertEquals(12, ship.getComponent(8, 9).getId());

        assertEquals("DoubleCannon", ship.getComponent(8, 8).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals(doubleCannon, ship.getComponent(8, 8));
        assertTrue(listDoubleCannons.contains(expectedDouble));
        assertEquals(13, ship.getComponent(8, 8).getId());

        int x = listSingleCannons.getFirst().getValue().x;
        int y = listSingleCannons.getFirst().getValue().y;
        assertEquals(singleCannon, ship.getComponent(x, y));
        assertEquals(FUNCTION, ship.getComponent(x, y).getFront());
    }
}