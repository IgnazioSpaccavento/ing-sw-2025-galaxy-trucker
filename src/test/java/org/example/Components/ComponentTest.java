package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComponentTest {

    @Test
    void showComponent() {
        BatteryComponent bt = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.DOUBLE, ConnectionType.SINGLE, ConnectionType.SMOOTH, 2, 2);
        bt.showComponent();
    }

    @Test
    void shiftClockWise90() {
    }

    @Test
    void discoverComponent() {
    }

    @Test
    void getCovered() {
    }

    @Test
    void getId() {
    }

    @Test
    void getFront() {
    }

    @Test
    void getLeft() {
    }

    @Test
    void getRight() {
    }

    @Test
    void getBack() {
    }

    @Test
    void getConnectionType() {
    }

    @Test
    void printComponent() {
    }

    @Test
    void printDirection() {
    }

    @Test
    void getGraphicalConnectionType() {
    }
}