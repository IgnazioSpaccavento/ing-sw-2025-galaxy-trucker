package org.example.View.TUI.stateviews;

import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;;

public class ShipBuildingStateTUIView {
    private final Ship ship;
    private final ShipTUIView shipTUIView;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
        this.shipTUIView = new ShipTUIView(ship);
    }

    public void render() {
        System.out.println("=========================");
        System.out.println("        SHIP VIEW        ");
        System.out.println("=========================");
        System.out.println(shipTUIView.render());

        System.out.println("=========================");
        System.out.println("     BOOKED COMPONENTS   ");
        System.out.println("=========================");
        ship.getBookedComponents().forEach(component ->
                System.out.println(component.printComponent()));

        System.out.println("=========================");
        System.out.println("     TOOK COMPONENT      ");
        System.out.println("=========================");
        if (ship.getTookComponent() != null) {
            System.out.println(ship.getTookComponent().showComponent());
        } else {
            System.out.println("None");
        }

        System.out.println("=========================");
        System.out.println("    UNCOVERED CONNECTORS ");
        System.out.println("=========================");
        System.out.println("Number of exposed connectors: " + ship.getExposedConnectors());
    }
}
