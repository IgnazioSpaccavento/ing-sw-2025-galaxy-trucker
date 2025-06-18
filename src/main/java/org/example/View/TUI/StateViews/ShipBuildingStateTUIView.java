package org.example.View.TUI.StateViews;

import org.example.Components.Component;
import org.example.Ship.Ship;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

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

        System.out.println("LOCAL COMPONENT - Front: " + tookComponent.getFront() +
                " Right: " + tookComponent.getRight() +
                " Back: " + tookComponent.getBack() +
                " Left: " + tookComponent.getLeft());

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

        String frontConn = getGraphicalConnectionType(component.getFront(), Direction.FRONT);
        String rightConn = getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
        String backConn = getGraphicalConnectionType(component.getBack(), Direction.BACK);
        String leftConn = getGraphicalConnectionType(component.getLeft(), Direction.LEFT);
        String componentSymbol = getComponentTypeSymbol(component);

        sb.append("┌─").append(frontConn).append("─┐\n");
        sb.append(leftConn).append(" ").append(componentSymbol).append(" ").append(rightConn).append("\n");
        sb.append("└─").append(backConn).append("─┘");

        return sb.toString();
    }

    private String getGraphicalConnectionType(ConnectionType type, Direction direction) {
        if (type == null) return " ";

        return switch (type) {
            case UNIVERSAL -> "3";
            case DOUBLE -> "2";
            case SINGLE -> "1";
            case FUNCTION -> switch (direction) {
                case FRONT -> "↑";
                case BACK -> "↓";
                case LEFT -> "←";
                case RIGHT -> "→";
            };
            case SMOOTH -> switch (direction) {
                case FRONT, BACK -> "─";
                case LEFT, RIGHT -> "│";
            };
        };
    }

    public String debugRenderTookComponent() {
        Component tookComponent = ship.getTookComponent();

        if (tookComponent == null) {
            return "No component taken";
        }

        System.out.println("DEBUG TUI - Front: " + tookComponent.getFront());
        System.out.println("DEBUG TUI - Right: " + tookComponent.getRight());
        System.out.println("DEBUG TUI - Back: " + tookComponent.getBack());
        System.out.println("DEBUG TUI - Left: " + tookComponent.getLeft());

        return renderComponentWithConnections(tookComponent);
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