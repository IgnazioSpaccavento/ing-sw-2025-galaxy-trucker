package org.example.Ship;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.junit.jupiter.api.*;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {
    private Ship ship;

    @BeforeEach
    void setup() {
        ship = new ShipOne();
    }

    @Test
    void testPutAndGetComponent() {
        Component cannon = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, SMOOTH, 1);
        ship.putComponent(6, 6, cannon);

        assertEquals(cannon, ship.getComponent(6, 6));

        List<MutablePair<Component, Point>> list = ship.getComponentType(SingleCannon.class);
        assertEquals(1, list.size());
        assertEquals(new Point(6, 6), list.getFirst().getValue());
    }

    @Test
    void testTakeAndLeaveComponent() {
        Component engine = new SingleEngine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2);
        ship.takeComponent(engine);
        assertEquals(engine, ship.getTookComponent());

        Component left = ship.leaveComponent();
        assertEquals(engine, left);
        assertNull(ship.getTookComponent());
    }

    @Test
    void testBookAndUseComponent() {
        Component cabine = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, true);
        ship.bookComponent(cabine);
        assertEquals(1, ship.getBookableComponent());
        assertTrue(ship.getBookedComponents().contains(cabine));

        ship.useBookedComponent(cabine);
        assertEquals(2, ship.getBookableComponent());
        assertFalse(ship.getBookedComponents().contains(cabine));
    }

    @Test
    void testIsCorrectComponentAndIsCabine() {
        Component cabine = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 4, false);
        ship.putComponent(7, 7, cabine);
        assertTrue(ship.isCorrectComponent(Cabine.class, new Point(7, 7)));
        assertFalse(ship.isCorrectComponent(SingleCannon.class, new Point(7, 7)));
        assertTrue(ship.isCabine(7, 7));
        assertFalse(ship.isCabine(0, 0));
    }

    @Test
    void testCannonAndEngineStrength() {
        ship.putComponent(6, 6, new SingleCannon(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 7));
        ship.putComponent(6, 7, new SingleCannon(SMOOTH, FUNCTION, FUNCTION, FUNCTION, 8));
        assertEquals(1.5, ship.getCannonStrength());
        assertEquals(1.5, ship.getSingleCannonStrength());

        ship = new ShipOne();
        ship.putComponent(6, 6, new SingleEngine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 9));
        assertEquals(1.0, ship.getEngineStrength());
        assertEquals(1.0, ship.getSingleEngineStrength());

    }

    @Test
    void testCargoRemovalOrder() {
        CargoHold hold = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 10, false, 3);
        hold.addCargo(Color.RED);
        hold.addCargo(Color.GREEN);
        hold.addCargo(Color.RED);
        ship.putComponent(6, 6, hold);
        List<Color> cargo = new ArrayList<>();
        cargo.add(Color.RED);
        cargo.add(Color.GREEN);
        cargo.add(Color.RED);
        assertEquals(cargo, ship.getCargo());

        List<Color> result = ship.getCargoToRemove(3);
        assertEquals(3, result.size());
        assertEquals(Color.RED, result.get(0));
        assertEquals(Color.RED, result.get(1));
        assertEquals(Color.GREEN, result.get(2));
    }

    @Test
    void testGetVulnerableComponentAllDirections() {
        int center = 7;
        int dice = 7;
        for (int x = 0; x < center - 1; x++) {
            ship.putComponent(x, dice, new Empty(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -2));
        }
        for (int x = center + 2; x < ship.getShipMatrix().length; x++) {
            ship.putComponent(x, dice, new Empty(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -2));
        }
        for (int y = 0; y < dice - 1; y++) {
            ship.putComponent(center, y, new Empty(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -2));
        }
        for (int y = dice + 2; y < ship.getShipMatrix()[0].length; y++) {
            ship.putComponent(center, y, new Empty(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -2));
        }

        ship.putComponent(center, center, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));
        ship.putComponent(center - 1, center, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));
        ship.putComponent(center + 1, center, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));
        ship.putComponent(center, center - 1, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));
        ship.putComponent(center, center + 1, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));

        assertEquals(new Point(center - 1, center), ship.getVulnerableComponent(dice, Direction.FRONT));
        assertEquals(new Point(center + 1, center), ship.getVulnerableComponent(dice, Direction.BACK));
        assertEquals(new Point(center, center - 1), ship.getVulnerableComponent(dice, Direction.LEFT));
        assertEquals(new Point(center, center + 1), ship.getVulnerableComponent(dice, Direction.RIGHT));
    }

    @Test
    void testChainLossDisconnects() {
        ship.putComponent(7, 7, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));

        Cabine c1 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        Cabine c2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.putComponent(5, 5, c1);
        ship.putComponent(5, 6, c2);
        ship.addAdjacency(new Point(5, 5));
        ship.addAdjacency(new Point(5, 6));

        ship.loseComponent(5, 5);
        assertEquals("Empty", ship.getComponent(5, 5).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals("Empty", ship.getComponent(5, 6).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals("Cabine", ship.getComponent(7, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
    }

    @Test
    void testSetEmptyAndNotPlaceable() {
        ship.setEmptyInRange(0, 1, 0, 1);
        assertEquals("Empty", ship.getComponent(0, 0).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals("Empty", ship.getComponent(1, 1).getClass().getSimpleName(), "Il componente non è quello corretto.");

        ship.setNotPlaceableInRow(2, new int[]{2,3});
        assertEquals("NotPlaceble", ship.getComponent(2, 2).getClass().getSimpleName(), "Il componente non è quello corretto.");
        assertEquals("NotPlaceble", ship.getComponent(2, 3).getClass().getSimpleName(), "Il componente non è quello corretto.");
    }

    @Test
    void testNumAstronautAndBatteries() {
        Cabine cabin1 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, false);
        cabin1.setNumAstronauts(3);
        Cabine cabin2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        cabin2.setNumAstronauts(2);
        ship.putComponent(5,5, cabin1);
        ship.putComponent(5,6, cabin2);
        assertEquals(5, ship.getNumAstronaut());

        BatteryComponent b1 = new BatteryComponent(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 5, 2);
        BatteryComponent b2 = new BatteryComponent(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 3, 3);
        ship.putComponent(4,4, b1);
        ship.putComponent(4,5, b2);
        assertEquals(2, ship.getComponentType(BatteryComponent.class).size());
    }

    @Test
    void testGetBookedComponent() {
        Component cabine = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.bookComponent(cabine);
        assertEquals(cabine, ship.getBookedComponent(0));
    }

    @Test
    void testGetNumBatteries() {
        BatteryComponent battery = new BatteryComponent(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 5, 2);
        ship.putComponent(4, 4, battery);
        int actual = ship.getComponentType(BatteryComponent.class).size();
        assertEquals(1, actual);
    }

    @Test
    void testSetNumAstronaut() {
        Cabine cabin1 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, false);
        cabin1.setNumAstronauts(2);
        Cabine cabin2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        cabin2.setNumAstronauts(2);

        ship.putComponent(5, 5, cabin1);
        ship.putComponent(5, 6, cabin2);

        assertEquals(4, ship.getNumAstronaut());
    }

    @Test
    void testPurpleAlienInCabins() {
        Cabine cabinWithPurpleAlien = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        cabinWithPurpleAlien.addAlien(Color.PINK);

        ship.putComponent(5, 5, cabinWithPurpleAlien);

        int purpleCount = 0;
        for (MutablePair<Component, Point> pair : ship.getComponentType(Cabine.class)) {
            Cabine cabin = (Cabine) pair.getKey();
            if (cabin.hasPurpleAlien()) {
                purpleCount++;
            }
        }

        assertEquals(1, purpleCount, "Ci può essere al massimo un alieno viola");
    }

    @Test
    void testBrownAlienInCabins() {
        Cabine cabinWithBrownAlien = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        cabinWithBrownAlien.addAlien(Color.BLACK);

        ship.putComponent(5, 5, cabinWithBrownAlien);

        int brownCount = 0;
        for (MutablePair<Component, Point> pair : ship.getComponentType(Cabine.class)) {
            Cabine cabin = (Cabine) pair.getKey();
            if (cabin.hasBrownAlien()) {
                brownCount++;
            }
        }

        assertEquals(1, brownCount, "Ci può essere al massimo un alieno viola");
    }

    @Test
    void testComponentIsNull() {
        assertFalse(ship.isCorrectComponent(Cabine.class, new Point(0, 0)));
    }

//    @Test
//    void testPrintShipDoesNotThrow() {
//        BatteryComponent battery = new BatteryComponent(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 5, 2);
//        ship.putComponent(6, 6, battery);
//
//        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
//        ship.putComponent(7, 7, cabin);
//
//        assertDoesNotThrow(() -> ship.printShip());
//    }

    @Test
    void testCannonAndEngineStrengthWithAliens() {
        ship.putComponent(6, 6, new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 7));
        ship.putComponent(6, 7, new SingleCannon(SMOOTH, FUNCTION, SMOOTH, UNIVERSAL, 8));
        ship.putComponent(6, 8, new SingleEngine(UNIVERSAL, SMOOTH, SMOOTH, FUNCTION, 9));

        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 10, false);
        cabin.addAlien(Color.BLACK);
        ship.putComponent(6, 9, cabin);
        Cabine cabin2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 11, false);
        cabin2.addAlien(Color.PINK);
        ship.putComponent(5, 9, cabin2);

        assertEquals(3.5, ship.getCannonStrength());
        assertEquals(1, ship.getPurpleAlien());
        assertEquals(3.0, ship.getEngineStrength());
        assertEquals(1, ship.getBrownAlien());
    }

//    @Test
//    void testPrintShipLegend() {
//        assertEquals("""
//                Legend:
//                🛸 - Cabine
//                🔫 - SingleCannon
//                🔫D - DoubleCannon
//                🚂 - SingleEngine
//                🚂D - DoubleEngine
//                🔋 - BatteryComponent
//                🛡️ - Shield
//                ⚙️ - StructuralModules
//                👽 - VitalSupport
//                📦 - CargoHold
//                ⬜ - Empty
//                ❌ - NotPlaceble
//
//                Connection Types Legend:
//                Front/Back: Universal: 3 - Double: 2 - Single: 1 - Function: ↑/↓ - Smooth: ─
//                Left/Right: Universal: 3 - Double: 2 - Single: 1 - Function: ←/→ - Smooth: │
//
//                """, ship.printShipLegend());
//    }
}
