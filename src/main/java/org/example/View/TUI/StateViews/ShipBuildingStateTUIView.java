package org.example.View.TUI.StateViews;

import org.example.Ship.Ship;

public class ShipBuildingStateTUIView {
    private final Ship ship;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
    }

    public String renderInstructions() {
        return "Ship Building State!";
    }

    public String renderBookedComponent() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ship.getBookedComponents().size(); i++) {
            sb.append(ship.getBookedComponents().get(i).printComponent()).append("\n");
        }
        return sb.toString();
    }

    public String renderTookComponent() {
        return ship.getTookComponent().showComponent();
    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  take component            - Take a component from the deck
                  book component            - Book a component
                  take booked component     - Get a reserved component (requires index)
                  put component             - Place a component on the ship (requires coordinates)
                  shift component           - Rotate the current component
                  leave component           - Discard the current component
                  ready                     - Report that you have finished building the ship
                  show booked components    - Print booked components
                """;
    }

}