package org.example.View.TUI.StateViews;

import org.example.Components.Component;
import org.example.Ship.Ship;

public class ShipBuildingStateTUIView {
    private final Ship ship;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
    }

    public String renderInstructions() {
        return "Ship Building State!";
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
                """;
    }

    public String renderSmallDecks(int numSmallDecks) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("┌─────────┐");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│    ").append(i).append("    │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("└─────────┘");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        return sb.toString();
    }

    public String renderTookComponent() {
        Component tookComponent = ship.getTookComponent();

        if (tookComponent == null) {
            return "No component taken";
        }

        return renderComponentWithConnections(tookComponent);
    }

    public String renderBookedComponent() {
        if (ship.getBookedComponents().isEmpty()) {
            return "No booked components";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ship.getBookedComponents().size(); i++) {
            Component bookedComp = ship.getBookedComponents().get(i);
            sb.append(renderComponentWithConnections(bookedComp));
            if (i < ship.getBookedComponents().size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String renderComponentWithConnections(Component component) {
        if (component == null) {
            return "No component";
        }

        StringBuilder sb = new StringBuilder();

        String frontConn = getConnectionSymbol(component.getFront());
        String rightConn = getConnectionSymbol(component.getRight());
        String backConn = getConnectionSymbol(component.getBack());
        String leftConn = getConnectionSymbol(component.getLeft());
        String componentSymbol = getComponentTypeSymbol(component);

        sb.append("┌─").append(frontConn).append("─┐\n");
        sb.append(leftConn).append(" ").append(componentSymbol).append(" ").append(rightConn).append("\n");
        sb.append("└─").append(backConn).append("─┘");

        return sb.toString();
    }

    private String getConnectionSymbol(org.example.EnumerationType.ConnectionType connectionType) {
        if (connectionType == null) {
            return "?";
        }

        return switch (connectionType) {
            case UNIVERSAL -> "3";
            case DOUBLE -> "2";
            case SINGLE -> "1";
            case FUNCTION -> "F";
            case SMOOTH -> "─";
            default -> "?";
        };
    }

    private String getComponentTypeSymbol(Component component) {
        if (component == null) {
            return "?";
        }

        String className = component.getClass().getSimpleName();

        return switch (className) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡️";
            case "StructuralModules" -> "⚙️";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            default -> "⚙️";
        };
    }
}