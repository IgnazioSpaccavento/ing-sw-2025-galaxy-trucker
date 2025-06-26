package org.example.View.TUI;

import java.beans.PropertyChangeListener;

import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ComponentViews.ComponentTUIView;

public class ShipTUIView implements PropertyChangeListener {
    private final Ship ship;
    private volatile boolean needsRefresh = true; // Flag per indicare se la vista deve essere aggiornata
    private String cachedShipDetails = null; // Cache per i dettagli della nave
    
    // Sistema di invalidazione globale per tutte le istanze
    private static volatile long globalInvalidationTimestamp = System.currentTimeMillis();
    private long lastRefreshTimestamp = 0;

    public ShipTUIView(Ship ship) {
        this.ship = ship;
        // Se la nave supporta PropertyChangeSupport, registriamoci come listener
        if (ship instanceof java.beans.PropertyChangeListener) {
            // Questo permetterebbe di essere notificati quando la nave cambia
            // ma per ora implementiamo un meccanismo più semplice
        }
    }

    /**
     * Invalida tutte le cache delle ShipTUIView esistenti
     * Metodo statico chiamato dal TUIRenderer
     */
    public static void invalidateAllCaches() {
        globalInvalidationTimestamp = System.currentTimeMillis();
    }

    /**
     * Controlla se questa istanza ha bisogno di aggiornamento
     */
    private boolean shouldRefresh() {
        return needsRefresh || lastRefreshTimestamp < globalInvalidationTimestamp;
    }

    /**
     * Marca la vista come bisognosa di aggiornamento
     */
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
     * Questa versione senza parametri forza sempre un refresh per garantire dati aggiornati.
     */
    public String renderCompactShipDetails() {
        // Forza sempre un refresh quando chiamato senza parametri per garantire dati aggiornati
        markForRefresh();
        return renderCompactShipDetails(null);
    }
    
    /**
     * Renders a compact table with detailed information about the ship's status,
     * including pending changes from the snapshot.
     */
    public String renderCompactShipDetails(java.util.Map<java.awt.Point, org.example.Network.DTO.Component.CabineData> pendingChanges) {
        // Se abbiamo cambiamenti pendenti o se serve un refresh, ricalcola sempre
        if (pendingChanges != null || shouldRefresh() || cachedShipDetails == null) {
            cachedShipDetails = generateShipDetails(pendingChanges);
            needsRefresh = false;
        }
        
        return cachedShipDetails;
    }

    /**
     * Genera i dettagli della nave, considerando eventuali cambiamenti pendenti
     */
    private String generateShipDetails(java.util.Map<java.awt.Point, org.example.Network.DTO.Component.CabineData> pendingChanges) {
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
                    
                    // Controlla se ci sono cambiamenti pendenti per questa cabina
                    java.awt.Point pos = new java.awt.Point(i, j);
                    org.example.Network.DTO.Component.CabineData pendingCabin = null;
                    if (pendingChanges != null) {
                        pendingCabin = pendingChanges.get(pos);
                    }
                    
                    if (pendingCabin != null) {
                        // Usa i dati del preview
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
                        // Usa i dati attuali - forza sempre un refresh per essere sicuri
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
                    .collect(java.util.stream.Collectors.joining(", "));
            sb.append("    - Covered Directions: ").append(directions).append("\n");
        }

        // --- Vital Support ---
        sb.append("  🧬 Vital Support:\n");
        java.util.Map<String, Integer> vitalSupportColors = new java.util.HashMap<>();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] instanceof org.example.Components.VitalSupport) {
                    org.example.Components.VitalSupport vital = (org.example.Components.VitalSupport) matrix[i][j];
                    String color = colorToString(vital.getAlienColor());
                    vitalSupportColors.put(color, vitalSupportColors.getOrDefault(color, 0) + 1);
                }
            }
        }
        if (vitalSupportColors.isEmpty()) {
            sb.append("    - None\n");
        } else {
            for (java.util.Map.Entry<String, Integer> entry : vitalSupportColors.entrySet()) {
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
                }
                shipDisplay.append(" ");
            }
            shipDisplay.append("\n");
        }

        return shipDisplay.toString();
    }

    // Converte il Color in stringa (Black, Pink, ecc)
    private String colorToString(java.awt.Color color) {
        if (color.equals(java.awt.Color.BLACK)) return "Black";
        if (color.equals(java.awt.Color.PINK)) return "Pink";
        // Altri colori se servono
        return color.toString();
    }

    // Restituisce l'emoji giusta per la legenda
    private String getVitalSupportEmoji(String color) {
        if (color.equalsIgnoreCase("Black")) return "🟤";
        if (color.equalsIgnoreCase("Pink")) return "🟣";
        return "❓";
    }

    @Override
    public void propertyChange(java.beans.PropertyChangeEvent evt) {
        // Quando riceviamo una notifica di cambiamento, marca per il refresh
        if ("shipChanged".equals(evt.getPropertyName())) {
            markForRefresh();
        } else {
            markForRefresh();
        }
    }
}

