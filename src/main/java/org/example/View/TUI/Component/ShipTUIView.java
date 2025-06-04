package org.example.View.TUI;

import org.example.Ship.Ship;
import org.example.Components.Component;

public class ShipTUIView {

    private final Ship ship;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
    }

    public String render() {
        StringBuilder sb = new StringBuilder();

        sb.append(printLegend()).append("\n");
        sb.append(printGrid()).append("\n");

        return sb.toString();
    }

    private String printLegend() {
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

    private String printGrid() {
        StringBuilder sb = new StringBuilder();

        // Intestazione colonne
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
                    String[] compLines = component.showComponent().split("\n");
                    for (int i = 0; i < 3; i++) {
                        rowLines[i] += compLines[i];
                    }
                } else {
                    // Spazio vuoto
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
}
