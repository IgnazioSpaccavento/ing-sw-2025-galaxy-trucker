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
    public void setup(){
        ship = new ShipOne();
    }

//    @Test
//    public void testPutComponent(){
//        Component singleCannon = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, SMOOTH, 12);
//        Component doubleCannon = new DoubleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, SMOOTH, 13);
//
//        ship.putComponent(5, 5, singleCannon);
//        ship.putComponent(6, 6, doubleCannon);
//
//        List<MutablePair<Component, Point>> listSingleCannons = ship.getComponentType(SingleCannon.class);
//        List<MutablePair<Component, Point>> listDoubleCannons = ship.getComponentType(DoubleCannon.class);
//
//        MutablePair<Component, Point> expectedSingle = new MutablePair<>(singleCannon, new Point(8, 9));
//        MutablePair<Component, Point> expectedDouble = new MutablePair<>(doubleCannon, new Point(8, 8));
//
//        assertInstanceOf(SingleCannon.class, ship.getComponent(5, 5));
//        assertEquals(singleCannon, ship.getComponent(5, 5));
//        assertTrue(listSingleCannons.contains(expectedSingle));
//        assertEquals(12, ship.getComponent(5, 5).getId());
//
//        assertInstanceOf(DoubleCannon.class, ship.getComponent(6, 6));
//        assertEquals(doubleCannon, ship.getComponent(6, 6));
//        assertTrue(listDoubleCannons.contains(expectedDouble));
//        assertEquals(13, ship.getComponent(6, 6).getId());
//
//        int x = listSingleCannons.get(0).getValue().x;
//        int y = listSingleCannons.get(0).getValue().y;
//        assertEquals(singleCannon, ship.getComponent(x, y));
//        assertEquals(ship.getComponent(x, y).getFront(), FUNCTION);
//    }

    @Test
    public void testIsCorrectComponent(){
        Ship ship = new ShipOne();
        Component c = new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 31);
        ship.putComponent(7, 8, c);
        assertTrue(ship.isCorrectComponent(SingleEngine.class, new Point(7, 8)));
    }
}
