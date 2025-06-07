package org.example.View.TUI;

import org.example.Components.Component;
import org.example.Ship.Ship;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.concurrent.*;

public class ShipTUIView implements PropertyChangeListener {
    private final Ship ship;
    private boolean batchRemovalMode = false;
    private boolean removalHappened = false;


    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> scheduledRender = null;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String property = evt.getPropertyName();

        switch (property) {
            case "beginBatchRemoval":
                beginBatchRemoval();
                break;

            case "endBatchRemoval":
                endBatchRemoval();
                break;

            case "componentRemoved":
                if (batchRemovalMode) {
                    removalHappened = true;
                } else {
                    System.out.println("\n[Ship updated - componentRemoved]");
                    System.out.println(render());
                }
                break;

            case "componentAdded":
            case "componentBooked":
            case "bookedComponentUsed":
            case "tookComponentChanged":
                if (!batchRemovalMode) {
                    System.out.println("\n[Ship updated - " + property + "]");
                    System.out.println(render());
                }
                break;
        }
    }


    public void beginBatchRemoval() {
        batchRemovalMode = true;
        removalHappened = false;
    }

    public void endBatchRemoval() {
        batchRemovalMode = false;
        if (removalHappened) {
            System.out.println("\n[Ship updated - batch removal complete]");
            System.out.println(render());
        }
    }

    public String render() {
        return printLegend() + "\n" + printGrid() + "\n";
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
}
