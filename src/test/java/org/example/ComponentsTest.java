package org.example;

import org.example.Components.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class ComponentsTest {
    BatteryComponent battery;
    Cabine cabin;
    CargoHold cargoHold;
    DoubleCannon doubleCannon;
    DoubleEngine doubleEngine;
    Empty empty;
    NotPlaceble notPlaceble;
    Shield shield;
    SingleCannon singleCannon;
    SingleEngine singleEngine;
    StructuralModules structuralModules;
    VitalSupport vitalSupport;

    @BeforeEach
    void setup() {
        battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2);
        cabin = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false);
        cargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2);
        doubleCannon = new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 1);
        doubleEngine = new DoubleEngine(UNIVERSAL, SMOOTH, SMOOTH, FUNCTION, 1);
        empty = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 1);
        notPlaceble = new NotPlaceble(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 1);
        shield = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 1);
        singleCannon = new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 1);
        singleEngine = new SingleEngine(UNIVERSAL, SMOOTH, SMOOTH, FUNCTION, 1);
        structuralModules = new StructuralModules(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1);
        vitalSupport = new VitalSupport(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, Color.BLACK);
    }
    
    @Test
    void testShiftClockWise90() {
        battery.shiftClockWise90();
        assertEquals(SMOOTH, battery.getFront());
    }

    @Test
    void testGetCovered() {
        assertTrue(battery.getCovered());
    }

    @Test
    void testDiscoverComponent() {
        battery.discoverComponent();
        assertFalse(battery.getCovered());
    }

    @Test
    void testPrintDirection() {
    }

    @Test
    void testGetConnectionType() {
        assertEquals(SMOOTH, battery.getConnectionType(FRONT));
        assertEquals(SMOOTH, battery.getConnectionType(LEFT));
        assertEquals(SMOOTH, battery.getConnectionType(RIGHT));
        assertEquals(UNIVERSAL, battery.getConnectionType(BACK));
    }

    @Test
    void testAddBattery() {
        battery.removeBattery();
        battery.removeBattery();
        battery.addBattery(2);
        assertEquals(2, battery.getAvailability());
        battery.removeBattery();
        battery.addBattery();
        assertEquals(2, battery.getAvailability());
    }

    @Test
    void testRemovePurpleAlien() {
        cabin.addAlien(Color.PINK);
        cabin.removeAstronaut(1);
        assertFalse(cabin.hasPurpleAlien());
    }

    @Test
    void testRemoveBrownAlien() {
        cabin.addAlien(Color.BLACK);
        cabin.removeAstronaut(1);
        assertFalse(cabin.hasBrownAlien());
    }

    @Test
    void testIsCentral() {
        assertFalse(cabin.getIsCentral());
    }

    @Test
    void testRemoveCargo() {
        cargoHold.addCargo(Color.GREEN);
        cargoHold.removeCargo(0);
        assertEquals(2, cargoHold.getAvailableSpace());
    }

    @Test
    void testGetCargo() {
        cargoHold.addCargo(Color.GREEN);
        assertEquals(Color.GREEN, cargoHold.getCargo(0));
    }

    @Test
    void testShiftClockWise90Engine() {
        assertThrows(IllegalCallerException.class, () -> {doubleEngine.shiftClockWise90();});
        assertThrows(IllegalCallerException.class, () -> {singleEngine.shiftClockWise90();});
    }

    @Test
    void testShiftClockWise90Shield() {
        shield.shiftClockWise90();
        assertEquals(1, shield.getDir1());
    }

    @Test
    void testGetDir1() {
        assertEquals(0, shield.getDir1());
    }

    @Test
    void testGetDir2() {
        assertEquals(1, shield.getDir2());
    }

    @Test
    void testGetAlienColor() {
        assertEquals(Color.BLACK, vitalSupport.getAlienColor());
    }



}
