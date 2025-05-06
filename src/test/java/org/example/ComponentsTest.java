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
    public void setup() {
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
    public void testShowComponent() {
        assertEquals("Battery Component! ID: " + battery.getId(), battery.showComponent());
        assertEquals("Cabine! ID: " + cabin.getId(), cabin.showComponent());
        assertEquals("Cargo Hold! ID: " + cargoHold.getId(), cargoHold.showComponent());
        assertEquals("Double Cannon! ID: " + doubleCannon.getId(), doubleCannon.showComponent());
        assertEquals("Double Engine! ID: " + doubleEngine.getId(), doubleEngine.showComponent());
        assertEquals("Empty", empty.showComponent());
        assertEquals("Not Placeble", notPlaceble.showComponent());
        assertEquals("Shield! ID: " + shield.getId(), shield.showComponent());
        assertEquals("Single Cannon! ID: " + singleCannon.getId(), singleCannon.showComponent());
        assertEquals("Single Engine! ID: " + singleEngine.getId(), singleEngine.showComponent());
        assertEquals("Structural Module! ID: " + structuralModules.getId(), structuralModules.showComponent());
        assertEquals("Vital Support! ID: " + vitalSupport.getId(), vitalSupport.showComponent());
    }

    @Test
    public void testPrintComponent() {
        assertEquals(" 🔋" + battery.printDirection()+ " ", battery.printComponent());
        assertEquals(" 🛸" + cabin.printDirection() + " ", cabin.printComponent());
        assertEquals(" 📦" + cargoHold.printDirection() + " ", cargoHold.printComponent());
        assertEquals("🔫🔫" + doubleCannon.printDirection(), doubleCannon.printComponent());
        assertEquals("🚂🚂" + doubleEngine.printDirection(), doubleEngine.printComponent());
        assertEquals("  ⬜  ", empty.printComponent());
        assertEquals("  ❌  ", notPlaceble.printComponent());
        assertEquals(" 🛡️" + shield.printDirection() + " ", shield.printComponent());
        assertEquals(" 🔫" + singleCannon.printDirection() + " ", singleCannon.printComponent());
        assertEquals(" 🚂" + singleEngine.printDirection() + " ", singleEngine.printComponent());
        assertEquals(" ⚙️" + structuralModules.printDirection() + " ", structuralModules.printComponent());
        assertEquals(" 👽" + vitalSupport.printDirection() + " ", vitalSupport.printComponent());
    }

    @Test
    public void testShiftClockWise90() {
        battery.shiftClockWise90();
        assertEquals(SMOOTH, battery.getFront());
    }

    @Test
    public void testGetCovered() {
        assertTrue(battery.getCovered());
    }

    @Test
    public void testDiscoverComponent() {
        battery.discoverComponent();
        assertFalse(battery.getCovered());
    }

    @Test
    public void testPrintDirection() {
        battery.shiftClockWise90();
        assertEquals(" 🔋" + battery.printDirection()+ " ", battery.printComponent());
        battery.shiftClockWise90();
        assertEquals(" 🔋" + battery.printDirection()+ " ", battery.printComponent());
        battery.shiftClockWise90();
        assertEquals(" 🔋" + battery.printDirection()+ " ", battery.printComponent());
    }

    @Test
    public void testGetConnectionType() {
        assertEquals(SMOOTH, battery.getConnectionType(FRONT));
        assertEquals(SMOOTH, battery.getConnectionType(LEFT));
        assertEquals(SMOOTH, battery.getConnectionType(RIGHT));
        assertEquals(UNIVERSAL, battery.getConnectionType(BACK));
    }

    @Test
    public void testAddBattery() {
        battery.removeBattery();
        battery.removeBattery();
        battery.addBattery(2);
        assertEquals(2, battery.getAvailability());
    }

    @Test
    public void testRemovePurpleAlien() {
        cabin.addAlien(Color.PINK);
        cabin.removeAstronaut(1);
        assertFalse(cabin.hasPurpleAlien());
    }

    @Test
    public void testRemoveBrownAlien() {
        cabin.addAlien(Color.BLACK);
        cabin.removeAstronaut(1);
        assertFalse(cabin.hasBrownAlien());
    }

    @Test
    public void testIsCentral() {
        assertFalse(cabin.getIsCentral());
    }

    @Test
    public void testRemoveCargo() {
        cargoHold.addCargo(Color.GREEN);
        cargoHold.removeCargo(0);
        assertEquals(2, cargoHold.getAvailableSpace());
    }

    @Test
    public void testGetCargo() {
        cargoHold.addCargo(Color.GREEN);
        assertEquals(Color.GREEN, cargoHold.getCargo(0));
    }

    @Test
    public void testShiftClockWise90Engine() {
        assertThrows(IllegalCallerException.class, () -> {doubleEngine.shiftClockWise90();});
        assertThrows(IllegalCallerException.class, () -> {singleEngine.shiftClockWise90();});
    }

    @Test
    public void testGetDir1() {
        assertEquals(1, shield.getDir2());
    }

    @Test
    public void testGetDir2() {
        assertEquals(1, shield.getDir2());
    }

    @Test
    public void testGetAlienColor() {
        assertEquals(Color.BLACK, vitalSupport.getAlienColor());
    }



}
