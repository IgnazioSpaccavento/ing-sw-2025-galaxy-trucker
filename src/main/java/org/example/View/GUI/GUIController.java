package org.example.View.GUI;

import org.example.Ship.Ship;

import javax.swing.*;
import java.awt.*;

public class GUIController {

    private final Ship ship;
    private final ShipPanel shipPanel;

    public GUIController(Ship ship) {
        this.ship = ship;
        this.shipPanel = new ShipPanel(ship);
        ship.addPropertyChangeListener(shipPanel);
        createAndShowGUI();
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Ship GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        frame.add(shipPanel, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
