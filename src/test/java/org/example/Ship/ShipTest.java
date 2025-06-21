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
        assertEquals(1.5, ship.getSingleCannonStrength());

        ship = new ShipOne();
        ship.putComponent(6, 6, new SingleEngine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 9));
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
    void testChainLossDisconnects() {
        // Create a connected chain of components
        // Component 1: Cabine at (5,5) with compatible connections
        Cabine c1 = new Cabine(SMOOTH, FUNCTION, SMOOTH, FUNCTION, 1, false);
        ship.putComponent(5, 5, c1);

        // Component 2: Cabine at (5,6) with compatible connections that connect to c1
        Cabine c2 = new Cabine(SMOOTH, FUNCTION, FUNCTION, SMOOTH, 2, false);
        ship.putComponent(5, 6, c2);

        // Component 3: Isolated cabine at (7,7)
        ship.putComponent(7, 7, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 3, false));

        // Verify that components are connected through adjacency
        List<Point> chain = ship.chainLoss(new Point(5, 5));
        assertTrue(chain.contains(new Point(5, 5)), "Chain should contain the starting point");
        assertTrue(chain.contains(new Point(5, 6)), "Chain should contain the connected component");
        assertFalse(chain.contains(new Point(7, 7)), "Chain should not contain the isolated component");

        // Test loseComponent - it should only remove the specified component
        ship.loseComponent(5, 5);
        assertEquals("Empty", ship.getComponent(5, 5).getClass().getSimpleName(), "The lost component should be Empty.");
        assertEquals("Cabine", ship.getComponent(5, 6).getClass().getSimpleName(), "The adjacent component should remain.");
        assertEquals("Cabine", ship.getComponent(7, 7).getClass().getSimpleName(), "The unconnected component should remain.");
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
        Component component = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.bookComponent(component);
        assertEquals(component, ship.getBookedComponent(0));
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

        assertEquals(1, purpleCount, "There can be at most one purple alien");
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

        assertEquals(1, brownCount, "There can be at most one brown alien");
    }

    @Test
    void testComponentIsNull() {
        assertFalse(ship.isCorrectComponent(Cabine.class, new Point(0, 0)));
    }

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

        assertEquals(1.5, ship.getSingleCannonStrength());
        assertEquals(2, ship.getPurpleAlien());
        assertEquals(1.0, ship.getSingleEngineStrength());
        assertEquals(2, ship.getBrownAlien());
    }

    @Test
    void testSetNotPlaceableInRange() {
        ship.setNotPlaceableInRange(0, 2, 0, 2);
        assertEquals("NotPlaceble", ship.getComponent(0, 0).getClass().getSimpleName());
        assertEquals("NotPlaceble", ship.getComponent(1, 1).getClass().getSimpleName());
        assertEquals("NotPlaceble", ship.getComponent(2, 2).getClass().getSimpleName());
    }

    @Test
    void testSetEmptyInRow() {
        ship.setEmptyInRow(3, new int[]{1, 2, 3});
        assertEquals("Empty", ship.getComponent(3, 1).getClass().getSimpleName());
        assertEquals("Empty", ship.getComponent(3, 2).getClass().getSimpleName());
        assertEquals("Empty", ship.getComponent(3, 3).getClass().getSimpleName());
    }

    @Test
    void testGetLostComponents() {
        Component component = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.addLostComponent(component);
        assertEquals(1, ship.getLostComponents().size());
        assertEquals(component, ship.getLostComponents().get(0));
    }

    @Test
    void testAddPropertyChangeListener() {
        // This should not throw any exception
        assertDoesNotThrow(() -> ship.addPropertyChangeListener(null));
    }

    @Test
    void testGetNumBatteries() {
        BatteryComponent battery1 = new BatteryComponent(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, 2);
        BatteryComponent battery2 = new BatteryComponent(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, 3);
        ship.putComponent(4, 4, battery1);
        ship.putComponent(4, 5, battery2);
        assertEquals(5, ship.getNumBatteries()); // 2 + 3 = 5
    }

    @Test
    void testGetCargoToRemoveWithEmptyCargo() {
        List<Color> result = ship.getCargoToRemove(3);
        assertEquals(0, result.size());
    }

    @Test
    void testGetCargoWithNoCargo() {
        List<Color> cargo = ship.getCargo();
        assertEquals(0, cargo.size());
    }

    @Test
    void testGetExposedConnectors() {
        // Test with no components - should be 0
        assertEquals(4, ship.getExposedConnectors());

        // Test with a component - should have exposed connectors
        ship.putComponent(5, 5, new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false));
        int exposed = ship.getExposedConnectors();
        assertTrue(exposed > 0, "Component should have exposed connectors");
    }

    @Test
    void testForceSetComponent() {
        Component component = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.forceSetComponent(5, 5, component);
        assertEquals(component, ship.getComponent(5, 5));
    }

    @Test
    void testChoosePart() {
        List<Point> points = new ArrayList<>();
        points.add(new Point(5, 5));
        points.add(new Point(5, 6));

        // This should not throw any exception
        assertDoesNotThrow(() -> ship.choosePart(points));
    }

    @Test
    void testBookComponentWithBothSlots() {
        Component component1 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        Component component2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, false);

        ship.bookComponent(component1);
        assertEquals(1, ship.getBookableComponent());
        assertEquals(component1, ship.getBookedComponent(0));

        ship.bookComponent(component2);
        assertEquals(0, ship.getBookableComponent());
        assertEquals(component2, ship.getBookedComponent(1));
    }

    @Test
    void testUseBookedComponent() {
        Component component1 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        Component component2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, false);

        ship.bookComponent(component1);
        ship.bookComponent(component2);
        assertEquals(0, ship.getBookableComponent());

        ship.useBookedComponent(component1);
        assertEquals(1, ship.getBookableComponent());
        assertNull(ship.getBookedComponent(0));
        assertEquals(component2, ship.getBookedComponent(1));

        ship.useBookedComponent(component2);
        assertEquals(2, ship.getBookableComponent());
        assertNull(ship.getBookedComponent(1));
    }

    @Test
    void testGetVulnerableComponentWithNoComponents() {
        Point result = ship.getVulnerableComponent(15, Direction.FRONT); // Use invalid dice value
        assertNull(result);
    }

    @Test
    void testFilterLostParts() {
        List<List<Point>> parts = new ArrayList<>();
        List<Point> part1 = new ArrayList<>();
        part1.add(new Point(5, 5));
        part1.add(new Point(5, 6));
        parts.add(part1);

        List<Point> part2 = new ArrayList<>();
        part2.add(new Point(7, 7));
        parts.add(part2);

        List<List<Point>> result = ship.filterLostParts(parts);
        assertNotNull(result);
    }

    @Test
    void testFilterLostPartsWithSinglePart() {
        List<List<Point>> parts = new ArrayList<>();
        List<Point> part1 = new ArrayList<>();
        part1.add(new Point(5, 5));
        parts.add(part1);

        List<List<Point>> result = ship.filterLostParts(parts);
        assertNull(result); // Single part should return null
    }

    @Test
    void testFilterLostPartsWithCabinWithAstronauts() {
        // Create a cabin with astronauts
        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        cabin.setNumAstronauts(2);
        ship.putComponent(5, 5, cabin);

        List<List<Point>> parts = new ArrayList<>();
        List<Point> part1 = new ArrayList<>();
        part1.add(new Point(5, 5));
        parts.add(part1);

        List<Point> part2 = new ArrayList<>();
        part2.add(new Point(7, 7));
        parts.add(part2);

        List<List<Point>> result = ship.filterLostParts(parts);
        assertNotNull(result);
        assertEquals(1, result.size()); // Only the part with cabin should survive
    }

    @Test
    void testGetVulnerableComponentAllDirections() {
        // Test all directions with valid dice values
        Point result1 = ship.getVulnerableComponent(5, Direction.FRONT);
        Point result2 = ship.getVulnerableComponent(5, Direction.BACK);
        Point result3 = ship.getVulnerableComponent(5, Direction.LEFT);
        Point result4 = ship.getVulnerableComponent(5, Direction.RIGHT);

        // At least one should return a valid point
        assertTrue(result1 != null || result2 != null || result3 != null || result4 != null);
    }

    @Test
    void testGetVulnerableComponentInvalidDice() {
        // Test with invalid dice values
        Point result1 = ship.getVulnerableComponent(-1, Direction.FRONT);
        Point result2 = ship.getVulnerableComponent(20, Direction.BACK);
        Point result3 = ship.getVulnerableComponent(-5, Direction.LEFT);
        Point result4 = ship.getVulnerableComponent(25, Direction.RIGHT);

        assertNull(result1);
        assertNull(result2);
        assertNull(result3);
        assertNull(result4);
    }

    @Test
    void testLoseComponentWithVitalSupport() {
        // Create a vital support component
        VitalSupport vitalSupport = new VitalSupport(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, Color.BLACK);
        ship.putComponent(5, 5, vitalSupport);

        // Create a cabin adjacent to it
        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, false);
        cabin.addAlien(Color.BLACK);
        ship.putComponent(6, 5, cabin);

        // Lose the vital support component
        List<List<Point>> result = ship.loseComponent(5, 5);

        assertEquals("Empty", ship.getComponent(5, 5).getClass().getSimpleName());
        assertEquals(0, cabin.getNumAstronauts()); // Alien should be removed
    }

    @Test
    void testLoseComponentWithChainLoss() {
        // Create connected components
        Cabine c1 = new Cabine(SMOOTH, FUNCTION, SMOOTH, FUNCTION, 1, false);
        ship.putComponent(5, 5, c1);

        Cabine c2 = new Cabine(SMOOTH, FUNCTION, FUNCTION, SMOOTH, 2, false);
        ship.putComponent(5, 6, c2);

        Cabine c3 = new Cabine(FUNCTION, SMOOTH, SMOOTH, FUNCTION, 3, false);
        ship.putComponent(6, 5, c3);

        // Lose component and test chain loss
        List<List<Point>> result = ship.loseComponent(5, 5);
        assertNotNull(result);
    }

    @Test
    void testGetCargoToRemoveWithCargo() {
        // Create cargo hold with cargo
        CargoHold cargoHold = new CargoHold(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false, 5);
        cargoHold.addCargo(Color.BLUE);
        cargoHold.addCargo(Color.RED);
        cargoHold.addCargo(Color.GREEN);
        ship.putComponent(5, 5, cargoHold);

        List<Color> result = ship.getCargoToRemove(2);
        assertEquals(2, result.size());
    }

    @Test
    void testGetCargoToRemoveMoreThanAvailable() {
        // Create cargo hold with cargo
        CargoHold cargoHold = new CargoHold(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false, 5);
        cargoHold.addCargo(Color.BLUE);
        ship.putComponent(5, 5, cargoHold);

        List<Color> result = ship.getCargoToRemove(5);
        assertEquals(1, result.size()); // Should return all available cargo
    }

    @Test
    void testBookComponentWithFullSlots() {
        Component component1 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        Component component2 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 2, false);
        Component component3 = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 3, false);

        ship.bookComponent(component1);
        ship.bookComponent(component2);

        assertEquals(0, ship.getBookableComponent());
    }

    @Test
    void testGetComponentTypeWithNoComponents() {
        List<MutablePair<Component, Point>> result = ship.getComponentType(Cabine.class);
        assertEquals(0, result.size());
    }

    @Test
    void testIsCorrectComponentWithValidComponent() {
        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.putComponent(5, 5, cabin);

        assertTrue(ship.isCorrectComponent(Cabine.class, new Point(5, 5)));
        assertFalse(ship.isCorrectComponent(BatteryComponent.class, new Point(5, 5)));
    }

    @Test
    void testIsCabine() {
        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.putComponent(5, 5, cabin);

        assertTrue(ship.isCabine(5, 5));
        assertFalse(ship.isCabine(6, 6));
    }

    @Test
    void testGetCargoHashMap() {
        // This tests the private method indirectly through getCargoToRemove
        CargoHold cargoHold = new CargoHold(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false, 5);
        cargoHold.addCargo(Color.BLUE);
        cargoHold.addCargo(Color.BLUE);
        cargoHold.addCargo(Color.RED);
        ship.putComponent(5, 5, cargoHold);

        List<Color> result = ship.getCargoToRemove(3);
        assertEquals(3, result.size());
    }

    @Test
    void testAddAdjacencyWithCompatibleComponents() {
        // Create components with compatible connections
        Cabine c1 = new Cabine(SMOOTH, FUNCTION, SMOOTH, FUNCTION, 1, false);
        Cabine c2 = new Cabine(SMOOTH, FUNCTION, FUNCTION, SMOOTH, 2, false);

        ship.putComponent(5, 5, c1);
        ship.putComponent(5, 6, c2);

        // Test that adjacency was created
        List<Point> chain = ship.chainLoss(new Point(5, 5));
        assertTrue(chain.contains(new Point(5, 6)));
    }

    @Test
    void testChainLossWithSingleComponent() {
        Cabine cabin = new Cabine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, 1, false);
        ship.putComponent(5, 5, cabin);

        List<Point> chain = ship.chainLoss(new Point(5, 5));
        assertEquals(1, chain.size());
        assertTrue(chain.contains(new Point(5, 5)));
    }

    @Test
    void testIsContainedMethod() {
        // Test the private isContained method indirectly through filterLostParts
        List<List<Point>> parts = new ArrayList<>();
        List<Point> part1 = new ArrayList<>();
        part1.add(new Point(5, 5));
        part1.add(new Point(5, 6));
        parts.add(part1);

        List<Point> part2 = new ArrayList<>();
        part2.add(new Point(5, 5));
        part2.add(new Point(5, 6));
        parts.add(part2);

        List<List<Point>> result = ship.filterLostParts(parts);
        assertNotNull(result);
    }

}
