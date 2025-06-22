package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ComponentViews.ComponentTUIView;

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
     * Renders a single component with its connections using polymorphism
     */
    private String renderComponent(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }

        try {
            // Usa il polimorfismo per ottenere la vista appropriata e renderizzare il componente
            ComponentTUIView view = ComponentTUIView.createViewForComponent(component);
            return view.render(component);
            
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

    /**
     * Renders all enemy ships in a compact format
     */
    public void renderEnemyShips(List<Player> allPlayers, String currentPlayerNickname) {
        try {
            List<Player> otherPlayers = new ArrayList<>();

            for (Player p : allPlayers) {
                if (!p.getNickname().equals(currentPlayerNickname)) {
                    otherPlayers.add(p);
                }
            }

            if (otherPlayers.isEmpty()) {
                System.out.println("No other players to display");
                return;
            }

            for (Player otherPlayer : otherPlayers) {
                System.out.println("\n" + otherPlayer.getNickname() + "'s ship:");
                renderCompactEnemyShip(otherPlayer);
            }

        } catch (Exception e) {
            System.err.println("Error rendering enemy ships: " + e.getMessage());
        }
    }

    /**
     * Renders enemy ships in a more compact format for better space utilization
     */
    public String renderCompactEnemyShip(Player enemyPlayer) {
            if (enemyPlayer == null || enemyPlayer.getShip() == null) {
            return "Ship not available";
            }

            Ship enemyShip = enemyPlayer.getShip();
            Component[][] matrix = enemyShip.getShipMatrix();

            StringBuilder shipDisplay = new StringBuilder();

            for (int i = 5; i <= 9; i++) {
                for (int j = 4; j <= 10; j++) {
                    if (matrix != null && i < matrix.length && j < matrix[i].length) {
                        Component comp = matrix[i][j];
                        if (comp != null) {
                        // Usa il polimorfismo per ottenere il simbolo del componente
                        ComponentTUIView view = ComponentTUIView.createViewForComponent(comp);
                        // Per la vista compatta, usiamo solo il simbolo del componente
                        String symbol = view.getSymbol(comp);
                        shipDisplay.append(symbol);
                        } else {
                            shipDisplay.append("◻️");
                        }
                    } else {
                        shipDisplay.append("◻️");
                    }
                shipDisplay.append(" ");
            }
            shipDisplay.append("\n");
        }

        return shipDisplay.toString();
    }
}
