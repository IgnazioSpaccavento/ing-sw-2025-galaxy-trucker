package org.example.View.GUI;

import org.example.Ship.Ship;

import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class ShipPanel extends JPanel implements PropertyChangeListener {
    private final Ship ship;

    public ShipPanel(Ship ship) {
        this.ship = ship;
    }


    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String property = evt.getPropertyName();

        switch (property) {
            case "componentAdded":
            case "componentRemoved":
            case "componentBooked":
            case "bookedComponentUsed":
            case "tookComponentChanged":
            case "beginBatchRemoval":
            case "endBatchRemoval":
        }
    }
}
