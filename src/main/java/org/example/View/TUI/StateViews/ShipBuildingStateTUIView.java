package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ShipBuildingStateTUIView implements StateTUIView {
    private final Ship ship;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {
        Ship ship = player.getShip();
        int currentY = startY;
        int maxY = startY + maxHeight - 1;

        // Ship construction header
        buffer.writeString(2, currentY, "=== SHIP CONSTRUCTION ===", TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY += 2;
        
        // Available cargo space
        List<Color> cargo = ship.getCargo();
        buffer.writeString(2, currentY, "Cargo: " + cargo.size() + " items", TUIRenderer.COLOR_WHITE);
        currentY += 2;
        
        // Components section
        buffer.writeString(2, currentY, "Ship components:", TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;
        
        // Informazioni del giocatore
        if (currentY < maxY) {
            String playerInfo = String.format("Player: %s | Credits: %d | Astronauts: %d",
                player.getNickname(), player.getCredit(), player.getShip().getNumAstronaut());
            buffer.writeString(2, currentY, playerInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY += 2;
        }

        // Renderizza la nave e il componente preso side-by-side con discovered components
        if (currentY < maxY - 40) { 
            renderShipAndTookComponent(buffer, currentY, maxY);
            currentY += 30; 
        }
        
        if (currentY < maxY - 8) { 
            buffer.writeString(2, currentY, "📦 Small Decks Available:", TUIRenderer.COLOR_YELLOW);
            currentY++;

            // Assumiamo che ci siano 4 small decks per ora (puoi personalizzare)
            String smallDecksOutput = renderSmallDecks(4);
            String[] deckLines = smallDecksOutput.split("\n");
            for (String line : deckLines) {
                if (currentY >= maxY) break;
                buffer.writeString(4, currentY, line, TUIRenderer.COLOR_CYAN);
                currentY++;
            }
            currentY += 2;  
        }

        // Commands section (if there's space) - controllo ancora meno restrittivo
        if (currentY < maxY - 2) {  // Ridotto da 4 a 2
            buffer.writeString(2, currentY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            if (currentY < maxY) buffer.writeString(4, currentY++, "take <component> - Take a component from the deck", TUIRenderer.COLOR_GREEN);
            if (currentY < maxY) buffer.writeString(4, currentY++, "put <component> - Place a component on the ship", TUIRenderer.COLOR_GREEN);
            if (currentY < maxY) buffer.writeString(4, currentY++, "ready - Finish building the ship", TUIRenderer.COLOR_GREEN);
        }
    }

    @Override
    public String renderAvailableCommands() {
        return "";
    }

    /**
     * Renderizza la nave a sinistra, il componente preso al centro, i booked components a destra in alto, 
     * e i discovered components a destra in basso
     */
    private void renderShipAndTookComponent(TUIScreenBuffer buffer, int startY, int maxY) {
        // Ottieni le linee per il componente preso
        String[] componentLines = renderTookComponent().split("\n");

        // Ottieni le linee per i booked components
        String[] bookedLines = renderBookedComponent().split("\n");

        // Ottieni le linee per i discovered components
        List<Component> discoveredComponents = ship.getLostComponents().stream()
                .filter(component -> !component.getCovered())
                .toList();
        String[] discoveredLines = renderDiscoveredComponentsHorizontally(discoveredComponents).split("\n");

        // Calcola le dimensioni della nave
        String[] shipLines = renderShip().split("\n");

        int maxMainLines = Math.max(shipLines.length, componentLines.length);
        maxMainLines = Math.min(maxMainLines, maxY - startY - 15);

        buffer.writeString(4, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);

        for (int i = 0; i < Math.min(shipLines.length, maxMainLines); i++) {
            buffer.writeString(4, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        buffer.writeString(65, startY, "🔧 Component in hand:", TUIRenderer.COLOR_BRIGHT_GREEN);

        for (int i = 0; i < Math.min(componentLines.length, maxMainLines); i++) {
            buffer.writeString(65, startY + 2 + i, componentLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        buffer.writeString(90, startY, "📋 Booked Components:", TUIRenderer.COLOR_BRIGHT_PURPLE);

        int bookedEndY = startY + 2;
        for (int i = 0; i < Math.min(bookedLines.length, maxMainLines); i++) {
            buffer.writeString(90, startY + 2 + i, bookedLines[i], TUIRenderer.COLOR_PURPLE);
            bookedEndY = startY + 2 + i + 1;
        }

        // Renderizza i discovered components a destra sotto i booked (colonna 90)
        int discoveredStartY = bookedEndY + 2;
        if (discoveredStartY < maxY - 5) {
            buffer.writeString(65, discoveredStartY, "🔍 Discovered Components:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            
            if (discoveredComponents.isEmpty()) {
                buffer.writeString(65, discoveredStartY + 2, "No discovered components", TUIRenderer.COLOR_BRIGHT_BLACK);
            } else {
                for (int i = 0; i < discoveredLines.length && (discoveredStartY + 2 + i) < maxY; i++) {
                    buffer.writeString(65, discoveredStartY + 2 + i, discoveredLines[i], TUIRenderer.COLOR_YELLOW);
                }
            }
        }
    }

    /**
     * Renderizza i componenti scoperti uno accanto all'altro
     */
    private String renderDiscoveredComponentsHorizontally(List<Component> discoveredComponents) {
        if (discoveredComponents.isEmpty()) {
            return "No discovered components";
        }

        // Ottieni tutti i componenti renderizzati
        String[] componentRenderings = new String[discoveredComponents.size()];
        for (int i = 0; i < discoveredComponents.size(); i++) {
            Component component = discoveredComponents.get(i);
            componentRenderings[i] = renderComponentWithConnections(component);
        }

        // Se c'è solo un componente, ritorna direttamente
        if (componentRenderings.length == 1) {
            return "0: " + componentRenderings[0];
        }

        // Dividi ogni componente in linee
        String[][] componentLines = new String[componentRenderings.length][];
        int maxLines = 0;
        
        for (int i = 0; i < componentRenderings.length; i++) {
            componentLines[i] = componentRenderings[i].split("\n");
            maxLines = Math.max(maxLines, componentLines[i].length);
        }

        StringBuilder sb = new StringBuilder();
        
        // Prima riga: numeri dei componenti
        for (int i = 0; i < componentLines.length; i++) {
            sb.append("  ").append(i).append(":  ");
            if (i < componentLines.length - 1) {
                sb.append("    ");  // Spazio tra i componenti
            }
        }
        sb.append("\n");

        // Renderizza linea per linea
        for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
            for (int compIndex = 0; compIndex < componentLines.length; compIndex++) {
                if (lineIndex < componentLines[compIndex].length) {
                    sb.append(componentLines[compIndex][lineIndex]);
                } else {
                    // Riempi con spazi se il componente ha meno linee
                    sb.append("     ");  // 5 spazi (larghezza tipica di un componente)
                }
                
                if (compIndex < componentLines.length - 1) {
                    sb.append("    ");  // Spazio tra i componenti
                }
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Renderizza la nave utilizzando la stessa logica di ShipTUIView
     */
    private String renderShip() {
        StringBuilder sb = new StringBuilder();

        // Header con le coordinate delle colonne (aggiusto per lo spazio extra)
        sb.append("      ");  // Spazio extra per l'allineamento
        for (int col = 4; col <= 10; col++) {
            sb.append("   ").append(col).append("   ");  // Più spazio per separare le colonne
        }
        sb.append("\n");

        // Renderizza ogni riga della nave con spazio extra
        for (int row = 5; row <= 9; row++) {
            // Riga vuota sopra ogni riga di componenti (tranne la prima)
            if (row > 5) {
                sb.append("\n");
            }

            String[] rowLines = new String[]{"", "", "", ""};  // Una riga extra per lo spazio

            // Inizializza le linee della riga
            rowLines[0] = "      ";  // Riga vuota sopra
            rowLines[1] = "      ";  // Prima linea del componente
            rowLines[2] = row + "     ";  // Seconda linea del componente (con numero di riga)
            rowLines[3] = "      ";  // Terza linea del componente

            for (int col = 4; col <= 10; col++) {
                org.example.Components.Component component = ship.getComponent(row, col);
                if (component != null) {
                    String[] compLines = renderComponent(component).split("\n");
                    // Aggiungi spazio prima del componente
                    rowLines[0] += " ";  // Spazio vuoto sopra
                    for (int i = 0; i < 3 && i < compLines.length; i++) {
                        rowLines[i + 1] += " " + compLines[i];  // Spazio a sinistra del componente
                    }
                    // Aggiungi spazio dopo il componente
                    for (int i = 0; i < 4; i++) {
                        rowLines[i] += " ";  // Spazio a destra del componente
                    }
                } else {
                    // Spazio vuoto più ampio per celle vuote
                    for (int i = 0; i < 4; i++) {
                        rowLines[i] += "       ";  // 7 spazi per separare meglio
                    }
                }
            }

            // Stampa tutte le linee della riga
            for (String line : rowLines) {
                sb.append(line).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Renderizza un singolo componente utilizzando la stessa logica di ShipTUIView
     */
    private String renderComponent(org.example.Components.Component component) {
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
            return "┌────┐\n│ ER │\n└────┘";
        }
    }

    /**
     * Ottiene il simbolo per un componente
     */
    private String getComponentSymbol(org.example.Components.Component component) {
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

    @Override
    public String getStateTitle() {
        return "🚀 SHIP CONSTRUCTION - Build your ship! 🚀";
    }

    public String renderInstructions() {
        return "Ship Building State!";
    }

    public String renderSmallDecks(int numSmallDecks) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("┌─────────┐");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│    ").append(i).append("    │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("└─────────┘");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        return sb.toString();
    }

    public String renderTookComponent() {
        Component tookComponent = ship.getTookComponent();

        if (tookComponent != null) {
            String result = renderComponentWithConnections(tookComponent);
            return result;
        } else {
            return "Nessun componente in mano";
        }
    }

    public String renderBookedComponent() {
        if (ship.getBookedComponents().isEmpty()) {
            return "No booked components";
        }

        // Ottieni tutti i componenti renderizzati
        String[] componentRenderings = new String[ship.getBookedComponents().size()];
        for (int i = 0; i < ship.getBookedComponents().size(); i++) {
            Component bookedComp = ship.getBookedComponents().get(i);
            componentRenderings[i] = renderComponentWithConnections(bookedComp);
        }

        // Se c'è solo un componente, ritorna direttamente
        if (componentRenderings.length == 1) {
            return "0: " + componentRenderings[0];
        }

        // Dividi ogni componente in linee
        String[][] componentLines = new String[componentRenderings.length][];
        int maxLines = 0;
        
        for (int i = 0; i < componentRenderings.length; i++) {
            componentLines[i] = componentRenderings[i].split("\n");
            maxLines = Math.max(maxLines, componentLines[i].length);
        }

        StringBuilder sb = new StringBuilder();
        
        // Prima riga: numeri dei componenti
        for (int i = 0; i < componentLines.length; i++) {
            sb.append("  ").append(i).append(":  ");
            if (i < componentLines.length - 1) {
                sb.append("    ");  // Spazio tra i componenti
            }
        }
        sb.append("\n");

        // Renderizza linea per linea
        for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
            for (int compIndex = 0; compIndex < componentLines.length; compIndex++) {
                if (lineIndex < componentLines[compIndex].length) {
                    sb.append(componentLines[compIndex][lineIndex]);
                } else {
                    // Riempi con spazi se il componente ha meno linee
                    sb.append("     ");  // 5 spazi (larghezza tipica di un componente)
                }
                
                if (compIndex < componentLines.length - 1) {
                    sb.append("    ");  // Spazio tra i componenti
                }
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    private String renderComponentWithConnections(Component component) {
        if (component == null) {
            return "No component";
        }

        StringBuilder sb = new StringBuilder();

        String frontConn = getGraphicalConnectionType(component.getFront(), Direction.FRONT);
        String rightConn = getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
        String backConn = getGraphicalConnectionType(component.getBack(), Direction.BACK);
        String leftConn = getGraphicalConnectionType(component.getLeft(), Direction.LEFT);
        String componentSymbol = getComponentTypeSymbol(component);

        sb.append("┌─").append(frontConn).append("─┐\n");
        sb.append(leftConn).append(" ").append(componentSymbol).append(" ").append(rightConn).append("\n");
        sb.append("└─").append(backConn).append("─┘");

        return sb.toString();
    }

    private String getGraphicalConnectionType(ConnectionType type, Direction direction) {
        if (type == null) return " ";

        return switch (type) {
            case UNIVERSAL -> "3";
            case DOUBLE -> "2";
            case SINGLE -> "1";
            case FUNCTION -> switch (direction) {
                case FRONT -> "↑";
                case BACK -> "↓";
                case LEFT -> "←";
                case RIGHT -> "→";
            };
            case SMOOTH -> switch (direction) {
                case FRONT, BACK -> "─";
                case LEFT, RIGHT -> "│";
            };
        };
    }

    private String getComponentTypeSymbol(Component component) {
        if (component == null) {
            return "?";
        }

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
            default -> "⚙️";
        };
    }
}