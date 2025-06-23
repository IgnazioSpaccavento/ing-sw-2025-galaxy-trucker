package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import org.example.Components.Component;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ComponentViews.ComponentTUIView;
import java.util.Map;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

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

        // Header con le coordinate delle colonne
        sb.append("    ");
        for (int col = 4; col <= 10; col++) {
            sb.append("  ").append(col).append("  ");
        }
        sb.append("\n");

        // Renderizza ogni riga della nave
        for (int row = 5; row <= 9; row++) {
            String[] rowLines = new String[]{"", "", ""};

            rowLines[0] = "    ";
            rowLines[1] = String.format("%-4s", row);
            rowLines[2] = "    ";

            for (int col = 4; col <= 10; col++) {
                Component component = ship.getComponent(row, col);
                if (component != null) {
                    String[] compLines = renderComponent(component).split("\n");
                    for (int i = 0; i < 3 && i < compLines.length; i++) {
                        rowLines[i] += compLines[i];
                    }
                } else {
                    // Spazio vuoto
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

    public String renderCompactEnemyShip(Player enemyPlayer) {
        try {
            if (enemyPlayer == null || enemyPlayer.getShip() == null) {
                return "Ship not available";
            }

            Ship enemyShip = enemyPlayer.getShip();
            Component[][] matrix = enemyShip.getShipMatrix();

            StringBuilder shipDisplay = new StringBuilder();
            final int CELL_WIDTH = 3; // Larghezza visiva costante per ogni cella

            // Header con coordinate delle colonne
            shipDisplay.append("   ");
            for (int col = 4; col <= 10; col++) {
                shipDisplay.append(padToVisualWidth(String.valueOf(col), CELL_WIDTH));
            }
            shipDisplay.append("\n");

            // Renderizza ogni riga della nave
            for (int row = 5; row <= 9; row++) {
                // Numero della riga
                shipDisplay.append(padToVisualWidth(String.valueOf(row), 3));

                for (int col = 4; col <= 10; col++) {
                    String cellContent;

                    if (matrix != null && row < matrix.length && col < matrix[row].length) {
                        Component comp = matrix[row][col];
                        if (comp != null) {
                            switch (comp.getId()) {
                                case -1 -> cellContent = "❌"; // NotPlaceable
                                case -2 -> cellContent = "◻"; // Empty (uso carattere singolo)
                                default -> cellContent = getCompactComponentSymbol(comp);
                            }
                        } else {
                            cellContent = "◻"; // Null component
                        }
                    } else {
                        cellContent = "◻"; // Out of bounds
                    }

                    // Applica il padding per mantenere larghezza costante
                    shipDisplay.append(padToVisualWidth(cellContent, CELL_WIDTH));
                }
                shipDisplay.append("\n");
            }

            // Aggiungi più righe vuote per separare dalle Available Commands
            shipDisplay.append("\n\n\n");

            return shipDisplay.toString();

        } catch (Exception e) {
            return "Error rendering ship: " + e.getMessage();
        }
    }

    /**
     * Ottiene il simbolo emoji appropriato per un componente nella vista compatta
     */
    private String getCompactComponentSymbol(Component comp) {
        // Usa il polimorfismo per ottenere il simbolo del componente
        ComponentTUIView view = ComponentTUIView.createViewForComponent(comp);
        return view.getSymbol(comp);
    }

    /**
     * Renderizza un componente utilizzando il polimorfismo delle ComponentViews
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
     * Calcola la larghezza visiva di una stringa considerando che gli emoji occupano 2 caratteri di larghezza
     */
    private int getVisualWidth(String text) {
        if (text == null) return 0;

        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            if (isWideCharacter(codePoint)) {
                width += 2; // Gli emoji occupano 2 caratteri di larghezza
            } else {
                width += 1; // I caratteri normali occupano 1 carattere
            }
            i += Character.charCount(codePoint);
        }
        return width;
    }

    /**
     * Determina se un carattere è un emoji o altro carattere ampio
     */
    private boolean isWideCharacter(int codePoint) {
        // Range degli emoji più comuni
        return (codePoint >= 0x1F300 && codePoint <= 0x1F9FF) || // Miscellaneous Symbols and Pictographs
               (codePoint >= 0x1F600 && codePoint <= 0x1F64F) || // Emoticons
               (codePoint >= 0x2600 && codePoint <= 0x26FF) ||   // Miscellaneous Symbols
               (codePoint >= 0x2700 && codePoint <= 0x27BF) ||   // Dingbats
               (codePoint >= 0xFE00 && codePoint <= 0xFE0F) ||   // Variation Selectors
               (codePoint >= 0x1F1E6 && codePoint <= 0x1F1FF);   // Regional Indicator Symbols
    }

    /**
     * Riempie una stringa con spazi per raggiungere una larghezza visiva specifica
     */
    private String padToVisualWidth(String text, int targetWidth) {
        if (text == null) text = "";

        int currentWidth = getVisualWidth(text);
        int padding = Math.max(0, targetWidth - currentWidth);

        return text + " ".repeat(padding);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {}
}
