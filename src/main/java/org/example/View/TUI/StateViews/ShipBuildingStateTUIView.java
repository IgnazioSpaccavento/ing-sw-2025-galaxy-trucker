package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ShipBuildingStateTUIView implements StateTUIView {
    private final Ship ship;
    private ShipBuildingStateSnapshot shipBuildingSnapshot;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
        this.shipBuildingSnapshot = null;
    }
    
    // Metodo per aggiornare lo snapshot specifico
    public void setShipBuildingSnapshot(ShipBuildingStateSnapshot shipBuildingSnapshot) {
        this.shipBuildingSnapshot = shipBuildingSnapshot;
    }
    
    // Metodo per aggiornare lo snapshot generale (per compatibilità)
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        if (gameSnapshot != null && gameSnapshot.getShipBuildingStateSnapshot() != null) {
            this.shipBuildingSnapshot = gameSnapshot.getShipBuildingStateSnapshot();
        }
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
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

        // Renderizza la nave e il componente preso side-by-side
        if (currentY < maxY - 40) { 
            renderShipAndTookComponent(buffer, currentY, maxY);
            currentY += 30; 
        }
        
        if (currentY < maxY - 8) { 
            buffer.writeString(2, currentY, "📦 Small Decks Available:", TUIRenderer.COLOR_YELLOW);
            currentY++;

            // Usa le informazioni dai DTO se disponibili
            int smallDecksCount = 4; // Default
            if (shipBuildingSnapshot != null && shipBuildingSnapshot.getSmallDecksCount() != null) {
                smallDecksCount = shipBuildingSnapshot.getSmallDecksCount().size();
            }

            String smallDecksOutput = renderSmallDecks(smallDecksCount);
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
     * Renderizza la nave a sinistra, il componente preso al centro e i booked components a destra
     */
    private void renderShipAndTookComponent(TUIScreenBuffer buffer, int startY, int maxY) {
        // Ottieni le linee per il componente preso
        String[] componentLines = renderTookComponent().split("\n");

        // Ottieni le linee per i booked components
        String[] bookedLines = renderBookedComponent().split("\n");

        // Usa i DTO per gli uncovered components
        String[] uncoveredLines = renderUncoveredComponentsFromDTO().split("\n");

        // Calcola le dimensioni della nave
        String[] shipLines = renderShip().split("\n");

        // Determina il numero di righe da disegnare per la sezione principale
        int maxMainLines = Math.max(shipLines.length, Math.max(componentLines.length, bookedLines.length));
        maxMainLines = Math.min(maxMainLines, maxY - startY - 4); // Lascia spazio per titoli

        // Renderizza la nave sulla sinistra (colonna 4)
        buffer.writeString(4, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);

        for (int i = 0; i < Math.min(shipLines.length, maxMainLines); i++) {
            buffer.writeString(4, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza il componente al centro (colonna 65)
        buffer.writeString(65, startY, "🔧 Component in hand:", TUIRenderer.COLOR_BRIGHT_GREEN);

        for (int i = 0; i < Math.min(componentLines.length, maxMainLines); i++) {
            buffer.writeString(65, startY + 2 + i, componentLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        // Renderizza i booked components a destra (colonna 100)
        buffer.writeString(100, startY, "📋 Booked Components:", TUIRenderer.COLOR_BRIGHT_PURPLE);

        for (int i = 0; i < Math.min(bookedLines.length, maxMainLines); i++) {
            buffer.writeString(100, startY + 2 + i, bookedLines[i], TUIRenderer.COLOR_PURPLE);
        }

        // Renderizza gli uncovered components sotto i components in hand (colonna 65)
        int uncoveredStartY = startY + 8; // 3 righe di spazio
        if (uncoveredStartY < maxY - 5) {
            buffer.writeString(65, uncoveredStartY, "🔍 Uncovered Components:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            uncoveredStartY++;

            for (int i = 0; i < uncoveredLines.length && uncoveredStartY < maxY; i++) {
                buffer.writeString(65, uncoveredStartY + i, uncoveredLines[i], TUIRenderer.COLOR_YELLOW);
            }
        }
    }
    
    /**
     * Renderizza gli uncovered components utilizzando i DTO
     */
    private String renderUncoveredComponentsFromDTO() {
        if (shipBuildingSnapshot == null) {
            return "Snapshot not available";
        }
        
        List<ComponentData> uncoveredComponents = shipBuildingSnapshot.getUncoveredComponents();

        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            return "No uncovered components";
        }

        StringBuilder sb = new StringBuilder();
        
        // Calcola dinamicamente quanti componenti possono entrare per riga
        int terminalWidth = 120 - 10; // 110 caratteri disponibili
        int componentWidth = 5; // Larghezza di un componente renderizzato
        int spaceBetweenComponents = 4; // Spazio tra i componenti
        int numberLabelWidth = 4; // Spazio per "XX: " prima di ogni componente
        
        int totalWidthPerComponent = componentWidth + spaceBetweenComponents + numberLabelWidth;
        int componentsPerRow = Math.max(1, terminalWidth / totalWidthPerComponent);
        
        int totalComponents = uncoveredComponents.size();
        
        // Calcola quante righe servono
        int numberOfRows = (int) Math.ceil((double) totalComponents / componentsPerRow);
        
        for (int rowIndex = 0; rowIndex < numberOfRows; rowIndex++) {
            int startIndex = rowIndex * componentsPerRow;
            int endIndex = Math.min(startIndex + componentsPerRow, totalComponents);
            int componentsInThisRow = endIndex - startIndex;
            
            // Renderizza i componenti di questa riga
            String[] componentRenderings = new String[componentsInThisRow];
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                componentRenderings[i] = renderComponentDataWithConnections(uncoveredComponents.get(componentIndex));
            }

            // Dividi ogni componente in linee
            String[][] componentLines = new String[componentsInThisRow][];
            int maxLines = 0;
            
            for (int i = 0; i < componentsInThisRow; i++) {
                componentLines[i] = componentRenderings[i].split("\n");
                maxLines = Math.max(maxLines, componentLines[i].length);
            }

            // Prima riga: numeri dei componenti per questa riga
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                sb.append("  ").append(componentIndex).append(":  ");
                if (i < componentsInThisRow - 1) {
                    sb.append("    ");  // Spazio tra i componenti
                }
            }
            sb.append("\n");

            // Renderizza linea per linea per questa riga
            for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
                for (int compIndex = 0; compIndex < componentsInThisRow; compIndex++) {
                    if (lineIndex < componentLines[compIndex].length) {
                        sb.append(componentLines[compIndex][lineIndex]);
                    } else {
                        // Riempi con spazi se il componente ha meno linee
                        sb.append("     ");  // 5 spazi (larghezza tipica di un componente)
                    }
                    
                    if (compIndex < componentsInThisRow - 1) {
                        sb.append("    ");  // Spazio tra i componenti
                    }
                }
                sb.append("\n");
            }
            
            // Aggiungi una riga vuota tra le righe di componenti (tranne l'ultima)
            if (rowIndex < numberOfRows - 1) {
                sb.append("\n");
            }
        }

        return sb.toString();
    }
    
    /**
     * Renderizza un ComponentData con le sue connessioni
     */
    private String renderComponentDataWithConnections(ComponentData componentData) {
        if (componentData == null) {
            return "No component";
        }

        StringBuilder sb = new StringBuilder();

        String frontConn = getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT);
        String rightConn = getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT);
        String backConn = getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK);
        String leftConn = getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT);
        String componentSymbol = getComponentTypeSymbolFromData(componentData);

        sb.append("┌─").append(frontConn).append("─┐\n");
        sb.append(leftConn).append(" ").append(componentSymbol).append(" ").append(rightConn).append("\n");
        sb.append("└─").append(backConn).append("─┘");

        return sb.toString();
    }
    
    /**
     * Converte una stringa di ConnectionType in rappresentazione grafica
     */
    private String getGraphicalConnectionTypeFromString(String connectionType, Direction direction) {
        if (connectionType == null) return " ";

        return switch (connectionType) {
            case "UNIVERSAL" -> "3";
            case "DOUBLE" -> "2";
            case "SINGLE" -> "1";
            case "FUNCTION" -> switch (direction) {
                case FRONT -> "↑";
                case BACK -> "↓";
                case LEFT -> "←";
                case RIGHT -> "→";
            };
            case "SMOOTH" -> switch (direction) {
                case FRONT, BACK -> "─";
                case LEFT, RIGHT -> "│";
            };
            default -> " ";
        };
    }
    
    /**
     * Ottiene il simbolo per un componente da ComponentData
     */
    private String getComponentTypeSymbolFromData(ComponentData componentData) {
        if (componentData == null) {
            return "?";
        }

        String type = componentData.getType();
        if (type == null) {
            return "?";
        }

        return switch (type) {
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