package org.example.Ship;

import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import static org.example.EnumerationType.ConnectionType.*;

public class ShipOneTest{
    private ShipOne ship;

    @BeforeEach
    public void setup(){
        ship = new ShipOne();
    }

    @Test
    public void testPutComponent(){
        Component singleCannon = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, SMOOTH, 12);
        Component doubleCannon = new DoubleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, SMOOTH, 13);

        ship.putComponent(8, 9, singleCannon);
        ship.putComponent(8, 8, doubleCannon);

        List<MutablePair<Component, Point>> listSingleCannons = ship.getComponentType(SingleCannon.class);
        List<MutablePair<Component, Point>> listDoubleCannons = ship.getComponentType(DoubleCannon.class);

        MutablePair<Component, Point> expectedSingle = new MutablePair<>(singleCannon, new Point(8, 9));
        MutablePair<Component, Point> expectedDouble = new MutablePair<>(doubleCannon, new Point(8, 8));

        assertEquals(singleCannon, ship.getComponent(8, 9));
        assertTrue(listSingleCannons.contains(expectedSingle));

        assertEquals(doubleCannon, ship.getComponent(8, 8));
        assertTrue(listDoubleCannons.contains(expectedDouble));

        int x = (int) listSingleCannons.get(0).getValue().getX();
        int y = (int) listSingleCannons.get(0).getValue().getY();
        assertEquals(singleCannon, ship.getComponent(x, y));
        assertEquals(ship.getComponent(x, y).getFront(), FUNCTION);
    }


}
