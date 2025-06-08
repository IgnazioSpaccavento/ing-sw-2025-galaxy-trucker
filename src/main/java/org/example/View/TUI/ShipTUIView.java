package org.example.View.TUI;

import org.example.Components.Component;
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
            case "componentAdded":
            case "componentRemoved":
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
                    String[] compLines = component.showComponent().split("\n");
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

    public String renderEnemyShip() {
        String shipPrinting = "";

        for (int row = 5; row <= 9; row++) {
            for (int col = 4; col <= 10; col++) {
                shipPrinting += ship.getShipMatrix()[row][col].printEnemyComponent();
            }
            shipPrinting += "\n";
        }

        return shipPrinting; }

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
