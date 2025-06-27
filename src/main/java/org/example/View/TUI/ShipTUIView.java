package org.example.View.TUI;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.Components.VitalSupport;
import org.example.Network.DTO.Component.CabineData;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ComponentViews.ComponentTUIView;

public class ShipTUIView implements PropertyChangeListener {
    private final Ship ship;
    private volatile boolean needsRefresh = true; 
    private String cachedShipDetails = null; 
    
    
    private static volatile long globalInvalidationTimestamp = System.currentTimeMillis();
    private long lastRefreshTimestamp = 0;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
    }

    public static void invalidateAllCaches() {
        globalInvalidationTimestamp = System.currentTimeMillis();
    }

    private boolean shouldRefresh() {
        return needsRefresh || lastRefreshTimestamp < globalInvalidationTimestamp;
    }

    public void markForRefresh() {
        this.needsRefresh = true;
        this.cachedShipDetails = null;
        this.lastRefreshTimestamp = System.currentTimeMillis();
    }

    public String renderShip() {
        if (ship == null) {
            return "Ship not available";
        }

        StringBuilder sb = new StringBuilder();

        
        sb.append("    ");
        for (int col = 4; col <= 10; col++) {
            sb.append("  ").append(col).append("  ");
        }
        sb.append("\n");

        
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

    
    public String renderCompactShipDetails() {
        
        markForRefresh();
        return renderCompactShipDetails(null);
    }
    
    
    public String renderCompactShipDetails(Map<Point, CabineData> pendingChanges) {
        
        if (pendingChanges != null || shouldRefresh() || cachedShipDetails == null) {
            cachedShipDetails = generateShipDetails(pendingChanges);
            needsRefresh = false;
        }
        
        return cachedShipDetails;
    }

    
    private String generateShipDetails(Map<Point, CabineData> pendingChanges) {
        StringBuilder sb = new StringBuilder();
        sb.append("📊 Ship Details:\n");

        Component[][] matrix = ship.getShipMatrix();

        
        sb.append("  🛸 Cabins:\n");
        boolean hasCabins = false;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j].getClass() == Cabine.class) {
                    hasCabins = true;
                    Cabine cabin = (Cabine) matrix[i][j];
                    
                    
                    Point pos = new Point(i, j);
                    CabineData pendingCabin = null;
                    if (pendingChanges != null) {
                        pendingCabin = pendingChanges.get(pos);
                    }
                    
                    if (pendingCabin != null) {
                        
                        sb.append(String.format("    - Pos(%d,%d): ", i, j));
                        if (pendingCabin.isHasBrownAlien()) {
                            sb.append("🟤x1");
                        } else if (pendingCabin.isHasPurpleAlien()) {
                            sb.append("🟣x1");
                        } else {
                            sb.append(String.format("🧑x%d", pendingCabin.getNumAstronauts()));
                        }
                        sb.append(" [🔄 PENDING]");
                    } else {
                        
                        sb.append(String.format("    - Pos(%d,%d): 🧑x%d", i, j, cabin.getNumAstronauts()));
                        if (cabin.hasBrownAlien()) sb.append(", 🟤x1");
                        if (cabin.hasPurpleAlien()) sb.append(", 🟣x1");
                    }
                    sb.append("\n");
                }
            }
        }
        if (!hasCabins) {
            sb.append("    - None\n");
        }

        
        sb.append("  📦 Cargo Holds:\n");
        boolean hasCargo = false;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof CargoHold) {
                    hasCargo = true;
                    CargoHold cargo = (CargoHold) matrix[i][j];
                    sb.append(String.format("    - Pos(%d,%d): ", i, j));
                    
                    
                    if (cargo.getSpecial()) {
                        sb.append("Special ");
                    }
                    sb.append(String.format("Capacity: %d/%d", cargo.getCargo().size(), cargo.getSize()));
                    
                    if (cargo.getCargo().isEmpty()) {
                        sb.append(" - Empty\n");
                    } else {
                        String cargoSummary = cargo.getCargo().stream()
                            .collect(Collectors.groupingBy(e -> e, Collectors.counting()))
                            .entrySet().stream()
                            .map(entry -> String.format("%s x%d", getColorEmoji(entry.getKey()), entry.getValue()))
                            .collect(Collectors.joining(", "));
                        sb.append(" - Contents: ").append(cargoSummary).append("\n");
                    }
                }
            }
        }
        if (!hasCargo) {
            sb.append("    - None\n");
        }

        
        sb.append("  🔋 Batteries:\n");
        boolean hasBatteries = false;
        int totalBattery = 0;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof BatteryComponent) {
                    hasBatteries = true;
                    BatteryComponent battery = (BatteryComponent) matrix[i][j];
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

        
        sb.append(" 🪖  Shields:\n");
        Set<Integer> allDirections = new HashSet<>();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof Shield) {
                    Shield shield = (Shield) matrix[i][j];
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
                    .collect(Collectors.joining(", "));
            sb.append("    - Covered Directions: ").append(directions).append("\n");
        }

        
        sb.append("  🧬 Vital Support:\n");
        Map<String, Integer> vitalSupportColors = new HashMap<>();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof VitalSupport) {
                    VitalSupport vital = (VitalSupport) matrix[i][j];
                    String color = colorToString(vital.getAlienColor());
                    vitalSupportColors.put(color, vitalSupportColors.getOrDefault(color, 0) + 1);
                }
            }
        }
        if (vitalSupportColors.isEmpty()) {
            sb.append("    - None\n");
        } else {
            for (Map.Entry<String, Integer> entry : vitalSupportColors.entrySet()) {
                String color = entry.getKey();
                if(color.equals("Black")) color = "Brown";
                if(color.equals("Pink")) color = "Purple";
                int count = entry.getValue();
                String emoji = getVitalSupportEmoji(color);
                sb.append(String.format("    - %s %s x%d\n", emoji, color, count));
            }
        }

        return sb.toString();
    }

    private String getDirectionSymbol(int direction) {
        return switch (direction) {
            case 0 -> "N";
            case 1 -> "E";
            case 2 -> "S";
            case 3 -> "W";
            default -> "?";
        };
    }

    private String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.YELLOW)) return "🟨";
        return "⬜";
    }

    
    private String renderComponent(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }

        try {
            
            ComponentTUIView view = ComponentTUIView.createViewForComponent(component);
            return view.render(component);
            
        } catch (Exception e) {
            System.err.println("Error rendering component: " + e.getMessage());
            return "┌───┐\n│ER │\n└───┘";
        }
    }
    
    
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
                        
                        ComponentTUIView view = ComponentTUIView.createViewForComponent(comp);
                        
                        String symbol = view.getSymbol(comp);
                        shipDisplay.append(symbol);
                    } else {
                        shipDisplay.append("◻️");
                    }
                }
                shipDisplay.append(" ");
            }
            shipDisplay.append("\n");
        }

        return shipDisplay.toString();
    }

    
    private String colorToString(java.awt.Color color) {
        if (color.equals(java.awt.Color.BLACK)) return "Black";
        if (color.equals(java.awt.Color.PINK)) return "Pink";
        
        return color.toString();
    }

    
    private String getVitalSupportEmoji(String color) {
        if (color.equalsIgnoreCase("Black")) return "🟤";
        if (color.equalsIgnoreCase("Pink")) return "🟣";
        return "❓";
    }

    @Override
    public void propertyChange(java.beans.PropertyChangeEvent evt) {
        
        if ("shipChanged".equals(evt.getPropertyName())) {
            markForRefresh();
        } else {
            markForRefresh();
        }
    }
}

