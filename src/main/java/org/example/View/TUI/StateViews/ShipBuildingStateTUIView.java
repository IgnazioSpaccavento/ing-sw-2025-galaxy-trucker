package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;
import java.util.Map;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ShipBuildingStateTUIView implements StateTUIView {
    private final Ship ship;
    private final int level;
    private final Game game;
    private ShipBuildingStateSnapshot shipBuildingSnapshot;

    public ShipBuildingStateTUIView(Game game, Ship ship, int level) {
        this.game = game;
        this.ship = ship;
        this.level = level;
        this.shipBuildingSnapshot = null;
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

        // Verifica se il giocatore sta visualizzando una nave nemica
        boolean isViewingEnemyShip = false;
        String targetPlayerName = null;
        if (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerViewingShip() != null &&
            shipBuildingSnapshot.getPlayerViewingShip().containsKey(player.getNickname())) {
            
            isViewingEnemyShip = true;
            targetPlayerName = shipBuildingSnapshot.getPlayerViewingShip().get(player.getNickname());
        }

        if (isViewingEnemyShip && targetPlayerName != null) {
            // Modalità visualizzazione nave nemica
            renderEnemyShipView(buffer, currentY, maxY, player, targetPlayerName);
        } else {
            // Modalità normale
            renderNormalView(buffer, currentY, maxY, player);
        }
    }

    /**
     * Renderizza la visualizzazione normale con tutti gli elementi
     */
    private void renderNormalView(TUIScreenBuffer buffer, int currentY, int maxY, Player player) {
        // Verifica se il giocatore sta visualizzando un deck
        boolean isViewingDeck = (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerViewingDeck() != null &&
            shipBuildingSnapshot.getPlayerViewingDeck().containsKey(player.getNickname()));
        
        // Renderizza la nave e il contenuto a destra in base al contesto
        if (currentY < maxY - 15) {  
            if (isViewingDeck) {
                // Modalità visualizzazione deck: nave a sinistra, carte a destra
                renderShipAndDeckCards(buffer, currentY, maxY, player);
            } else {
                // Modalità normale: nave, componente preso e booked components
                renderShipAndTookComponent(buffer, currentY, maxY);
            }
            currentY += 20;
        }
        
        if (currentY < maxY - 8) { 
            buffer.writeString(2, currentY, "📦 Small Decks Available:", TUIRenderer.COLOR_YELLOW);
            currentY++;

            if (isViewingDeck) {
                // Il giocatore sta visualizzando un deck - mostra informazioni minimali
                int deckIndex = shipBuildingSnapshot.getPlayerViewingDeck().get(player.getNickname());
                
                buffer.writeString(4, currentY, "🔍 Currently viewing Deck " + deckIndex, TUIRenderer.COLOR_BRIGHT_YELLOW);
                currentY++;
                buffer.writeString(4, currentY, "💡 Cards are displayed to the right of your ship", TUIRenderer.COLOR_GREEN);
                currentY++;
                
            } else {
                // Visualizzazione normale dei deck disponibili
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
                
                // Mostra informazioni sui deck occupati
                if (shipBuildingSnapshot != null && shipBuildingSnapshot.getDeckOwners() != null) {
                    Map<Integer, String> deckOwners = shipBuildingSnapshot.getDeckOwners();
                    if (!deckOwners.isEmpty()) {
                        currentY++;
                        buffer.writeString(4, currentY, "🔒 Decks in use:", TUIRenderer.COLOR_RED);
                        currentY++;
                        for (Map.Entry<Integer, String> entry : deckOwners.entrySet()) {
                            if (currentY >= maxY) break;
                            buffer.writeString(6, currentY, "Deck " + entry.getKey() + " - " + entry.getValue(), TUIRenderer.COLOR_RED);
                            currentY++;
                        }
                    }
                }
            }
            currentY += 2;  
        }

        // Commands section
        if (currentY < maxY - 2) {
            buffer.writeString(2, currentY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            
            if (isViewingDeck) {
                // Comandi per visualizzazione deck
                if (currentY < maxY) buffer.writeString(4, currentY++, "leave deck - Exit the current deck view", TUIRenderer.COLOR_GREEN);
                if (currentY < maxY) buffer.writeString(4, currentY++, "take <index> - Take a card from the deck", TUIRenderer.COLOR_GREEN);
            } else {
                // Comandi normali
                if (player.getShip().getTookComponent() != null) {
                    if (currentY < maxY) buffer.writeString(4, currentY++, "put <position> - Place component (back/front/left/right)", TUIRenderer.COLOR_GREEN);
                    if (currentY < maxY) buffer.writeString(4, currentY++, "discard - Discard the component in hand", TUIRenderer.COLOR_GREEN);
                } else {
                    if (currentY < maxY) buffer.writeString(4, currentY++, "take <index> - Take a component from uncovered", TUIRenderer.COLOR_GREEN);
                    if (currentY < maxY) buffer.writeString(4, currentY++, "pick deck <index> - View contents of a small deck", TUIRenderer.COLOR_GREEN);
                }
                if (currentY < maxY) buffer.writeString(4, currentY++, "view ship <playerName> - View enemy ship in detail", TUIRenderer.COLOR_GREEN);
                if (currentY < maxY) buffer.writeString(4, currentY++, "ready - Finish building the ship", TUIRenderer.COLOR_GREEN);
            }
        }

        // Enemy Ships section - mostra solo se non si sta visualizzando un deck
        if (!isViewingDeck && currentY < maxY - 8 && game != null) {
            currentY += 2;
            buffer.writeString(2, currentY, "🚢 Other Players' Ships:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            currentY++;
            
            try {
                // Crea un'istanza temporanea di ShipTUIView per utilizzare il metodo renderEnemyShips
                ShipTUIView tempShipView = new ShipTUIView(player.getShip());
                
                // Ottieni la lista di tutti i giocatori
                List<Player> allPlayers = game.getConnectedPlayersList();
                List<Player> otherPlayers = new java.util.ArrayList<>();
                
                for (Player p : allPlayers) {
                    if (!p.getNickname().equals(player.getNickname())) {
                        otherPlayers.add(p);
                    }
                }
                
                if (otherPlayers.isEmpty()) {
                    buffer.writeString(4, currentY, "No other players to display", TUIRenderer.COLOR_WHITE);
                    currentY++;
                } else {
                    // Renderizza ogni nave nemica
                    for (Player otherPlayer : otherPlayers) {
                        if (currentY >= maxY - 6) break; // Lascia spazio per almeno una nave
                        
                        // Nome del giocatore
                        buffer.writeString(4, currentY, "🎮 " + otherPlayer.getNickname() + "'s ship:", TUIRenderer.COLOR_BRIGHT_CYAN);
                        currentY++;
                        
                        // Renderizza la nave compatta
                        String compactShip = renderCompactEnemyShip(otherPlayer);
                        String[] shipLines = compactShip.split("\n");
                        
                        for (String line : shipLines) {
                            if (currentY >= maxY) break;
                            buffer.writeString(6, currentY, line, TUIRenderer.COLOR_CYAN);
                            currentY++;
                        }
                        
                        currentY++; // Spazio tra le navi
                    }
                }
                
            } catch (Exception e) {
                buffer.writeString(4, currentY, "Error displaying enemy ships: " + e.getMessage(), TUIRenderer.COLOR_RED);
                currentY++;
            }
        }
    }

    /**
     * Renderizza la visualizzazione dettagliata della nave nemica
     */
    private void renderEnemyShipView(TUIScreenBuffer buffer, int currentY, int maxY, Player player, String targetPlayerName) {
        // Trova il giocatore target
        Player targetPlayer = null;
        if (game != null) {
            for (Player p : game.getConnectedPlayersList()) {
                if (p.getNickname().equals(targetPlayerName)) {
                    targetPlayer = p;
                    break;
                }
            }
        }

        if (targetPlayer == null) {
            buffer.writeString(4, currentY, "❌ Player '" + targetPlayerName + "' not found", TUIRenderer.COLOR_RED);
            currentY += 2;
            buffer.writeString(4, currentY, "💡 Use 'hide enemy ship' to return to normal view", TUIRenderer.COLOR_GREEN);
            return;
        }

        // Header per la visualizzazione dettagliata
        buffer.writeString(2, currentY, "🔍 DETAILED VIEW - " + targetPlayerName + "'s Ship", TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY += 2;

        // Renderizza le due navi side-by-side
        if (currentY < maxY - 15) {
            renderTwoShipsSideBySide(buffer, currentY, maxY, player, targetPlayer);
            currentY += 20;
        }

        // Comandi disponibili durante la visualizzazione
        if (currentY < maxY - 2) {
            buffer.writeString(2, currentY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            buffer.writeString(4, currentY, "hide enemy ship - Return to normal view", TUIRenderer.COLOR_GREEN);
        }
    }

    /**
     * Renderizza due navi affiancate (la propria a sinistra, quella nemica a destra)
     */
    private void renderTwoShipsSideBySide(TUIScreenBuffer buffer, int startY, int maxY, Player player, Player targetPlayer) {
        // Renderizza la nave del giocatore sulla sinistra (colonna 4)
        buffer.writeString(4, startY, "🚀 Your Ship (" + player.getNickname() + "):", TUIRenderer.COLOR_BRIGHT_BLUE);
        
        String[] playerShipLines = renderShipForPlayer(player).split("\n");
        for (int i = 0; i < Math.min(playerShipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(4, startY + 2 + i, playerShipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza la nave del target sulla destra (colonna 80)
        buffer.writeString(80, startY, "🎯 " + targetPlayer.getNickname() + "'s Ship:", TUIRenderer.COLOR_BRIGHT_RED);
        
        String[] targetShipLines = renderShipForPlayer(targetPlayer).split("\n");
        for (int i = 0; i < Math.min(targetShipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(80, startY + 2 + i, targetShipLines[i], TUIRenderer.COLOR_CYAN);
        }
    }

    /**
     * Renderizza la nave di un giocatore specifico
     */
    private String renderShipForPlayer(Player player) {
        if (player == null || player.getShip() == null) {
            return "Ship not available";
        }

        Ship ship = player.getShip();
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
            rowLines[1] = row + "   ";
            rowLines[2] = "    ";

            for (int col = 4; col <= 10; col++) {
                org.example.Components.Component component = ship.getComponent(row, col);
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
            return "Waiting for game data..."; // Messaggio più user-friendly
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
            rowLines[1] = row + "   ";
            rowLines[2] = "    ";

            for (int col = 4; col <= 10; col++) {
                org.example.Components.Component component = ship.getComponent(row, col);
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

    /**
     * Renderizza un singolo componente utilizzando la stessa logica di ShipTUIView
     */
    private String renderComponent(org.example.Components.Component component) {
        if (component == null)
            return "     \n     \n     ";

        try {
            if (component.getClass().getSimpleName().equals("Empty")) {
                return ".....\n.....\n.....";
            }
            if (component.getClass().getSimpleName().equals("NotPlaceble")) {
                return "#####\n#####\n#####";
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

    public String renderAvailableCommands() {
        String result = """
                  quit                   - Exit the game
                  take component            - Take a component from the deck
                  book component            - Book a component
                  take booked component     - Get a reserved component (requires index)
                  put component             - Place a component on the ship (requires coordinates)
                  shift component           - Rotate the current component
                  leave component           - Replace the current component in the uncovered components on the table
                  throw component           - Add the current component in the discarded components
                  choose part ship <index>
                """;
        if (level == 1) {
            result += "finish ship <position>    - Report that you have finished building the ship with the position that you want";
        } else {
            result += "ready                     - Report that you have finished building the ship";
        }
        // Controlla se il giocatore sta visualizzando un deck
        if (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerViewingDeck() != null &&
            shipBuildingSnapshot.getPlayerViewingDeck().containsKey("currentPlayer")) { // Placeholder per il nickname del giocatore
            result += "leave deck                - Exit the current deck view\n";
        }
        
        result += "ready                     - Report that you have finished building the ship";
        return result;  
    }

    public String renderSmallDecks(int numSmallDecks) {
        StringBuilder sb = new StringBuilder();

        // Prima riga: bordi superiori
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("┌─────────┐");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        // Seconda riga: spazi vuoti
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        // Terza riga: numeri dei deck
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("│    ").append(i).append("    │");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        // Quarta riga: spazi vuoti
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        // Quinta riga: bordi inferiori
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("└─────────┘");
            if (i < numSmallDecks - 1) {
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

    /**
     * Renderizza il contenuto di un deck selezionato
     */
    private String renderDeckContent(List<String> deckContent) {
        if (deckContent == null || deckContent.isEmpty()) {
            return "Empty deck";
        }
        
        StringBuilder sb = new StringBuilder();
        
        // Calcola quante carte possono stare per riga
        int terminalWidth = 80; // Larghezza disponibile
        int cardWidth = 12; // Larghezza di una carta renderizzata
        int spaceBetweenCards = 2; // Spazio tra le carte
        int cardsPerRow = Math.max(1, terminalWidth / (cardWidth + spaceBetweenCards));
        
        int totalCards = deckContent.size();
        int numberOfRows = (int) Math.ceil((double) totalCards / cardsPerRow);
        
        for (int rowIndex = 0; rowIndex < numberOfRows; rowIndex++) {
            int startIndex = rowIndex * cardsPerRow;
            int endIndex = Math.min(startIndex + cardsPerRow, totalCards);
            
            // Renderizza gli indici delle carte
            for (int i = startIndex; i < endIndex; i++) {
                sb.append(String.format("%2d: %-8s", i, deckContent.get(i)));
                if (i < endIndex - 1) {
                    sb.append("  ");
                }
            }
            sb.append("\n");
            
            // Renderizza le carte graficamente
            sb.append("┌──────────┐");
            for (int i = startIndex + 1; i < endIndex; i++) {
                sb.append("  ┌──────────┐");
            }
            sb.append("\n");
            
            for (int i = startIndex; i < endIndex; i++) {
                String cardSymbol = getCardSymbol(deckContent.get(i));
                sb.append("│    ").append(cardSymbol).append("    │");
                if (i < endIndex - 1) {
                    sb.append("  ");
                }
            }
            sb.append("\n");
            
            sb.append("└──────────┘");
            for (int i = startIndex + 1; i < endIndex; i++) {
                sb.append("  └──────────┘");
            }
            sb.append("\n\n");
        }
        
        return sb.toString();
    }
    
    /**
     * Ottiene il simbolo grafico per una carta basato sul nome
     */
    private String getCardSymbol(String cardName) {
        // Utilizza il metodo migliorato
        return getEnhancedCardSymbol(cardName);
    }

    /**
     * Ottiene un simbolo migliorato per le carte con colori distintivi
     */
    private String getEnhancedCardSymbol(String cardName) {
        if (cardName == null) return "❓";
        
        return switch (cardName) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "💥";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚀";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡️";
            case "StructuralModules" -> "⚙️";
            case "VitalSupport" -> "💨";
            case "CargoHold" -> "📦";
            default -> "🃏";
        };
    }

    /**
     * Renderizza una singola nave nemica in formato compatto
     */
    private String renderCompactEnemyShip(Player enemyPlayer) {
        try {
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
                            switch (comp.getId()) {
                                case -1 -> shipDisplay.append("❌");
                                case -2 -> shipDisplay.append("◻️");
                                default -> shipDisplay.append(getCompactComponentSymbol(comp));
                            }
                        } else {
                            shipDisplay.append("◻️");
                        }
                    } else {
                        shipDisplay.append("◻️");
                    }
                }
                shipDisplay.append("\n");
            }
            
            return shipDisplay.toString();

        } catch (Exception e) {
            return "Error rendering ship: " + e.getMessage();
        }
    }

    /**
     * Ottiene il simbolo compatto per un componente nelle navi nemiche
     */
    private String getCompactComponentSymbol(Component comp) {
        String className = comp.getClass().getSimpleName();

        return switch (className) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡";
            case "StructuralModules" -> "⚙";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            case "Empty" -> "📦";
            case "NotPlaceble" -> "◻️";
            default -> " ";
        };
    }

    /**
     * Renderizza la nave a sinistra e le carte del deck a destra
     */
    private void renderShipAndDeckCards(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        // Renderizza la nave sulla sinistra (colonna 4)
        buffer.writeString(4, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);
        
        String[] shipLines = renderShip().split("\n");
        for (int i = 0; i < Math.min(shipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(4, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza le carte del deck a destra (colonna 65)
        if (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerDeckView() != null &&
            shipBuildingSnapshot.getPlayerDeckView().containsKey(player.getNickname())) {
            
            int deckIndex = shipBuildingSnapshot.getPlayerViewingDeck().get(player.getNickname());
            List<String> deckContent = shipBuildingSnapshot.getPlayerDeckView().get(player.getNickname());
            
            buffer.writeString(65, startY, "🃏 Deck " + deckIndex + " Contents:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            
            if (deckContent != null && !deckContent.isEmpty()) {
                String[] cardLines = renderDeckCardsVertical(deckContent).split("\n");
                for (int i = 0; i < Math.min(cardLines.length, maxY - startY - 4); i++) {
                    buffer.writeString(65, startY + 2 + i, cardLines[i], TUIRenderer.COLOR_PURPLE);
                }
            } else {
                buffer.writeString(65, startY + 2, "📭 Empty deck", TUIRenderer.COLOR_WHITE);
            }
        }
    }

    /**
     * Renderizza le carte del deck in formato verticale ottimizzato per la visualizzazione a destra
     */
    private String renderDeckCardsVertical(List<String> deckContent) {
        if (deckContent == null || deckContent.isEmpty()) {
            return "No cards available";
        }
        
        StringBuilder sb = new StringBuilder();
        
        // Calcola quante carte possono stare per riga nel lato destro
        int availableWidth = 50; // Larghezza disponibile sul lato destro
        int cardWidth = 12; // Larghezza di una carta
        int spaceBetweenCards = 2; // Spazio tra le carte
        int cardsPerRow = Math.max(1, availableWidth / (cardWidth + spaceBetweenCards));
        
        int totalCards = deckContent.size();
        int numberOfRows = (int) Math.ceil((double) totalCards / cardsPerRow);
        
        for (int rowIndex = 0; rowIndex < numberOfRows; rowIndex++) {
            int startIndex = rowIndex * cardsPerRow;
            int endIndex = Math.min(startIndex + cardsPerRow, totalCards);
            
            // Prima riga: indici delle carte
            for (int i = startIndex; i < endIndex; i++) {
                sb.append(String.format("%-2d:", i));
                if (i < endIndex - 1) {
                    sb.append("     ");
                }
            }
            sb.append("\n");
            
            // Seconda riga: bordi superiori delle carte
            for (int i = startIndex; i < endIndex; i++) {
                sb.append("┌─────────┐");
                if (i < endIndex - 1) {
                    sb.append("  ");
                }
            }
            sb.append("\n");
            
            // Terza riga: nome della carta (abbreviato)
            for (int i = startIndex; i < endIndex; i++) {
                String cardName = deckContent.get(i);
                String abbreviated = abbreviateCardName(cardName);
                sb.append("│").append(String.format("%-9s", abbreviated)).append("│");
                if (i < endIndex - 1) {
                    sb.append("  ");
                }
            }
            sb.append("\n");
            
            // Quarta riga: simbolo della carta
            for (int i = startIndex; i < endIndex; i++) {
                String cardSymbol = getEnhancedCardSymbol(deckContent.get(i));
                sb.append("│    ").append(cardSymbol).append("    │");
                if (i < endIndex - 1) {
                    sb.append("  ");
                }
            }
            sb.append("\n");
            
            // Quinta riga: bordi inferiori
            for (int i = startIndex; i < endIndex; i++) {
                sb.append("└─────────┘");
                if (i < endIndex - 1) {
                    sb.append("  ");
                }
            }
            sb.append("\n\n");
        }
        
        return sb.toString();
    }
    
    /**
     * Abbrevia il nome di una carta per adattarlo alla visualizzazione
     */
    private String abbreviateCardName(String cardName) {
        if (cardName == null) return "Unknown";
        
        return switch (cardName) {
            case "BatteryComponent" -> "Battery";
            case "SingleCannon" -> "S.Cannon";
            case "DoubleCannon" -> "D.Cannon";
            case "SingleEngine" -> "S.Engine";
            case "DoubleEngine" -> "D.Engine";
            case "StructuralModules" -> "Struct";
            case "VitalSupport" -> "Support";
            case "CargoHold" -> "Cargo";
            default -> cardName.length() > 9 ? cardName.substring(0, 9) : cardName;
        };
    }
}
