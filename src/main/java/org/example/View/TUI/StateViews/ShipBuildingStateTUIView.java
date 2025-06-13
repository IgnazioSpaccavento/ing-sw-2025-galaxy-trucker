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

    public String renderSmallDecks(int numSmallDecks) {
        StringBuilder sb = new StringBuilder();
        
        // Prima riga dei rettangoli
        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("┌─────────┐");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");
        
        // Seconda riga vuota
        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");
        
        // Terza riga con gli indici
        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│    ").append(i).append("    │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");
        
        // Quarta riga vuota
        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");
        
        // Quinta riga dei rettangoli
        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("└─────────┘");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");
        
        return sb.toString();
    }

}