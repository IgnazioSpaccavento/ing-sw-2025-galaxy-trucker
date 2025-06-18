package org.example.Ship;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import static org.example.EnumerationType.ConnectionType.*;

public class ShipOneTest{
    private ShipOne ship;

    @BeforeEach
    void setup(){
        ship = new ShipOne();
    }

    @Test
    void testPutComponent() {
        Component singleCannon = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, SMOOTH, 21);
        Component doubleCannon = new DoubleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, SMOOTH, 22);

        ship.putComponent(6, 7, singleCannon);
        ship.putComponent(7, 7, doubleCannon);

        List<MutablePair<Component, Point>> listSingleCannons = ship.getComponentType(SingleCannon.class);
        List<MutablePair<Component, Point>> listDoubleCannons = ship.getComponentType(DoubleCannon.class);

        assertEquals("SingleCannon", ship.getComponent(6, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals(singleCannon, ship.getComponent(6, 7));
        assertEquals(21, ship.getComponent(6, 7).getId());

        assertTrue(listSingleCannons.stream().anyMatch(
                pair -> pair.getKey().equals(singleCannon) && pair.getValue().equals(new Point(6, 7))
        ));

        assertEquals("DoubleCannon", ship.getComponent(7, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals(doubleCannon, ship.getComponent(7, 7));
        assertEquals(22, ship.getComponent(7, 7).getId());

        assertTrue(listDoubleCannons.stream().anyMatch(
                pair -> pair.getKey().equals(doubleCannon) && pair.getValue().equals(new Point(7, 7))
        ));

        int x = listSingleCannons.getFirst().getValue().x;
        int y = listSingleCannons.getFirst().getValue().y;
        assertEquals(singleCannon, ship.getComponent(x, y));
        assertEquals(FUNCTION, ship.getComponent(x, y).getFront());
    }

    @Test
    void testIsCorrectComponent() {
        Component c = new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 32);
        ship.putComponent(7, 8, c);
        assertTrue(ship.isCorrectComponent(SingleEngine.class, new Point(7, 8)));
    }
}