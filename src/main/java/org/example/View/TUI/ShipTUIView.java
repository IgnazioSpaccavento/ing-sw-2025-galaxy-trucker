package org.example.View.TUI;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Ship.Ship;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class ShipTUIView implements PropertyChangeListener {
    private final Ship ship;
    private boolean batchRemovalMode = false;
    private boolean removalHappened = false;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case "beginBatchRemoval":
                beginBatchRemoval();
                break;
            case "endBatchRemoval":
                endBatchRemoval();
                break;
        }
    }

    public Ship getShip() {
        return ship;
    }

    public void beginBatchRemoval() {
        batchRemovalMode = true;
        removalHappened = false;
    }

    public void endBatchRemoval() {
        batchRemovalMode = false;
        if (removalHappened) {
            System.out.println("\n[Ship updated - batch removal complete]");
            System.out.println(renderShip());
        }
    }

    public String renderShip() { StringBuilder sb = new StringBuilder();

        sb.append("    ");
        for (int col = 4; col <= 10; col++) {
            sb.append("  ").append(col).append("  ");
        }
        sb.append("\n");

        for (int row = 5; row <= 9; row++) {
            String[] rowLines = new String[]{"", "", ""};

            rowLines[0] = "    ";
            rowLines[1] = row + "   ";
            rowLines[2] = "    ";

            for (int col = 4; col <= 10; col++) {
                Component component = ship.getComponent(row, col);
                if (component != null) {
                    String[] compLines = renderComponent(component).split("\n");
                    for (int i = 0; i < 3; i++) {
                        rowLines[i] += compLines[i];
                    }
                } else {
                    rowLines[0] += "      ";
                    rowLines[1] += "      ";
                    rowLines[2] += "      ";
                }
            }

            for (String line : rowLines) {
                sb.append(line).append("\n");
            }
        }

        return sb.toString();
    }

    private String getGraphicalConnectionType(ConnectionType type, Direction direction) {
        if (type == null) return " ";

        if (direction == Direction.FRONT) {
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "↑";
                case SMOOTH -> "─";
            };
        } else if (direction == Direction.BACK) {
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "↓";
                case SMOOTH -> "─";
            };
        } else if (direction == Direction.LEFT) {
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "←";
                case SMOOTH -> "│";
            };
        } else { // RIGHT
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "→";
                case SMOOTH -> "│";
            };
        }
    }

    private String getComponentSymbol(Component component) {
        if (component == null)
            return " ";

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
            case "Empty" -> "⬜";
            case "NotPlaceable" -> "❌";
            default -> "";
        };
    }

    private String renderComponent(Component component) {
        if (component == null)
            return "      \n      \n      ";

        try {
            if (component.getClass().getSimpleName().equals("Empty")) {
                return ".....\n.....\n.....\n";
            }
            if (component.getClass().getSimpleName().equals("NotPlaceble")) {
                return "#####\n#####\n#####\n";
            }

            String result = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐\n";
            result += getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + getComponentSymbol(component) + getGraphicalConnectionType(component.getRight(), Direction.RIGHT) + "\n";
            result += "└─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘";

            return result;
        } catch (Exception e) {
            System.err.println("CLIENT ERROR: Failed to render component: " + e.getMessage());
            return "┌────┐\n│ ER │\n└────┘";
        }
    }

    public String renderLegend() {
        return """
                Legend:
                🛸 - Cabine
                🔫 - SingleCannon
                🔫D - DoubleCannon
                🚂 - SingleEngine
                🚂D - DoubleEngine
                🔋 - BatteryComponent
                🛡️ - Shield
                ⚙️ - StructuralModules
                👽 - VitalSupport
                📦 - CargoHold
                ⬜ - Empty
                ❌ - NotPlaceble
                
                Connection Types Legend:
                Front/Back: Universal: 3 - Double: 2 - Single: 1 - Function: ↑/↓ - Smooth: ─
                Left/Right: Universal: 3 - Double: 2 - Single: 1 - Function: ←/→ - Smooth: │
                """;
    }
}
