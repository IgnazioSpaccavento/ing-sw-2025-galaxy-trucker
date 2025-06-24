package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import org.example.Components.Component;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ComponentViews.ComponentTUIView;

public class ShipTUIView implements PropertyChangeListener {
    private final Ship ship;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
    }

    public String renderShip() {
        if (ship == null) {
            return "Ship not available";
        }

        StringBuilder sb = new StringBuilder();

        // Header with column numbers
        sb.append("    ");
        for (int col = 4; col <= 10; col++) {
            sb.append("  ").append(col).append("  ");
        }
        sb.append("\n");

        // Renderizza ogni riga della nave
        for (int row = 5; row <= 9; row++) {
            String[] rowLines = new String[]{"", "", ""};

            rowLines[0] = "    ";
            rowLines[1] = String.format("%d   ", row);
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
     * Renders a compact table with detailed information about the ship's status.
     */
    public String renderCompactShipDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("📊 Ship Details:\n");

        Component[][] matrix = ship.getShipMatrix();

        // --- Cabins ---
        sb.append("  🛸 Cabins:\n");
        boolean hasCabins = false;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof org.example.Components.Cabine) {
                    hasCabins = true;
                    org.example.Components.Cabine cabin = (org.example.Components.Cabine) matrix[i][j];
                    sb.append(String.format("    - Pos(%d,%d): 🧑x%d", i, j, cabin.getNumAstronauts()));
                    if (cabin.hasBrownAlien()) sb.append(", 🟤x1");
                    if (cabin.hasPurpleAlien()) sb.append(", 🟣x1");
                    sb.append("\n");
                }
            }
        }
        if (!hasCabins) {
            sb.append("    - None\n");
        }

        // --- Cargo Holds ---
        sb.append("  📦 Cargo Holds:\n");
        boolean hasCargo = false;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof org.example.Components.CargoHold) {
                    hasCargo = true;
                    org.example.Components.CargoHold cargo = (org.example.Components.CargoHold) matrix[i][j];
                    sb.append(String.format("    - Pos(%d,%d): ", i, j));
                    
                    // Aggiungi informazioni su specialità e capacità
                    if (cargo.getSpecial()) {
                        sb.append("Special ");
                    }
                    sb.append(String.format("Capacity: %d/%d", cargo.getCargo().size(), cargo.getSize()));
                    
                    if (cargo.getCargo().isEmpty()) {
                        sb.append(" - Empty\n");
                    } else {
                        String cargoSummary = cargo.getCargo().stream()
                            .collect(java.util.stream.Collectors.groupingBy(e -> e, java.util.stream.Collectors.counting()))
                            .entrySet().stream()
                            .map(entry -> String.format("%s x%d", getColorEmoji(entry.getKey()), entry.getValue()))
                            .collect(java.util.stream.Collectors.joining(", "));
                        sb.append(" - Contents: ").append(cargoSummary).append("\n");
                    }
                }
            }
        }
        if (!hasCargo) {
            sb.append("    - None\n");
        }

        // --- Batteries ---
        sb.append("  🔋 Batteries:\n");
        boolean hasBatteries = false;
        int totalBattery = 0;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof org.example.Components.BatteryComponent) {
                    hasBatteries = true;
                    org.example.Components.BatteryComponent battery = (org.example.Components.BatteryComponent) matrix[i][j];
                    int availability = battery.getAvailability();
                    totalBattery += availability;
                    sb.append(String.format("    - Pos(%d,%d): ⚡x%d", i, j, availability));
                    sb.append("\n");
                }
            }
        }
        if (!hasBatteries) {
            sb.append("    - None\n");
        } else {
            sb.append(String.format("    - Total Units: %d\n", totalBattery));
        }

        // --- Shields ---
        sb.append(" 🪖  Shields:\n");
        java.util.Set<Integer> allDirections = new java.util.HashSet<>();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof org.example.Components.Shield) {
                    org.example.Components.Shield shield = (org.example.Components.Shield) matrix[i][j];
                    allDirections.add(shield.getDir1());
                    allDirections.add(shield.getDir2());
                }
            }
        }

        if (allDirections.isEmpty()) {
            sb.append("    - No coverage\n");
        } else {
            String directions = allDirections.stream()
                    .sorted()
                    .map(this::getDirectionSymbol)
                    .collect(java.util.stream.Collectors.joining(", "));
            sb.append("    - Covered Directions: ").append(directions).append("\n");
        }

        return sb.toString();
    }

    private String getDirectionSymbol(int direction) {
        switch (direction) {
            case 0: return "N";
            case 1: return "E";
            case 2: return "S";
            case 3: return "W"; // Ovest
            default: return "?";
        }
    }

    private String getColorEmoji(java.awt.Color color) {
        if (color.equals(java.awt.Color.RED)) return "🟥";
        if (color.equals(java.awt.Color.GREEN)) return "🟩";
        if (color.equals(java.awt.Color.BLUE)) return "🟦";
        if (color.equals(java.awt.Color.YELLOW)) return "🟨";
        return "⬜";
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

//    /**
//     * Renders all enemy ships in a compact format
//     */
//    public void renderEnemyShips(List<Player> allPlayers, String currentPlayerNickname) {
//        try {
//            List<Player> otherPlayers = new ArrayList<>();
//
//            for (Player p : allPlayers) {
//                if (!p.getNickname().equals(currentPlayerNickname)) {
//                    otherPlayers.add(p);
//                }
//            }
//
//            if (otherPlayers.isEmpty()) {
//                System.out.println("No other players to display");
//                return;
//            }
//
//            for (Player otherPlayer : otherPlayers) {
//                System.out.println("\n" + otherPlayer.getNickname() + "'s ship:");
//                renderCompactEnemyShip(otherPlayer);
//            }
//
//        } catch (Exception e) {
//            System.err.println("Error rendering enemy ships: " + e.getMessage());
//        }
//    }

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

