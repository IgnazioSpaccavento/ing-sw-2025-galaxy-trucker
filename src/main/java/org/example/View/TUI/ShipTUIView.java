package org.example.View.TUI;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Ship.Ship;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * View class for rendering ship representation in the TUI
 */
public class ShipTUIView implements PropertyChangeListener {
    private final Ship ship;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
    }

    public Ship getShip() {
        return ship;
    }

    /**
     * Renders the complete ship grid with components
     */
    public String renderShip() {
        StringBuilder sb = new StringBuilder();

        // Header with column numbers
        sb.append("    ");
        for (int col = 4; col <= 10; col++) {
            sb.append("  ").append(col).append("  ");
        }
        sb.append("\n");

        // Ship grid rows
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
                    // Empty space
                    rowLines[0] += "     ";
                    rowLines[1] += "     ";
                    rowLines[2] += "     ";
                }
            }

            for (String line : rowLines) {
                sb.append(line).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Gets the graphical representation of connection types based on direction
     */
    private String getGraphicalConnectionType(ConnectionType type, Direction direction) {
        if (type == null) return " ";

        return switch (direction) {
            case FRONT -> switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "↑";
                case SMOOTH -> "─";
            };
            case BACK -> switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "↓";
                case SMOOTH -> "─";
            };
            case LEFT -> switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "←";
                case SMOOTH -> "│";
            };
            case RIGHT -> switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "→";
                case SMOOTH -> "│";
            };
        };
    }

    /**
     * Gets the emoji symbol for a component type
     */
    private String getComponentSymbol(Component component) {
        if (component == null) return " ";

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
            default -> "?";
        };
    }

    /**
     * Renders a single component with its connections
     */
    private String renderComponent(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }

        try {
            String className = component.getClass().getSimpleName();
            
            // Special cases for Empty and NotPlaceable components
            if ("Empty".equals(className)) {
                return ".....\n.....\n.....";
            }
            if ("NotPlaceble".equals(className)) {
                return "#####\n#####\n#####";
            }

            // Standard component rendering with connections
            String topLine = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐";
            String middleLine = getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + 
                               getComponentSymbol(component) + 
                               getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
            String bottomLine = "└─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘";

            return topLine + "\n" + middleLine + "\n" + bottomLine;
            
        } catch (Exception e) {
            System.err.println("Error rendering component: " + e.getMessage());
            return "┌───┐\n│ER │\n└───┘";
        }
    }

    /**
     * Returns the legend explaining component symbols and connection types
     */
    public String renderLegend() {
        return """
                ═══════════════ LEGEND ═══════════════
                Components:
                🛸 - Cabine           🔫 - SingleCannon
                🔫D - DoubleCannon    🚂 - SingleEngine
                🚂D - DoubleEngine    🔋 - BatteryComponent
                🛡️ - Shield          ⚙️ - StructuralModules
                👽 - VitalSupport     📦 - CargoHold
                ⬜ - Empty            ❌ - NotPlaceable
                
                Connection Types:
                Front/Back: 3=Universal 2=Double 1=Single ↑↓=Function ─=Smooth
                Left/Right: 3=Universal 2=Double 1=Single ←→=Function │=Smooth
                ═══════════════════════════════════════
                """;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

    }
}
