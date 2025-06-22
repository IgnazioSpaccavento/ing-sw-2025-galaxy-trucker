package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.Network.DTO.AdventureCardData;

// Import per le AdventureCard
import org.example.AdventureCard.*;
import org.example.AdventureCard.ExternalAttack.*;

// Import per le AdventureCardTUIView
import org.example.View.TUI.AdventureCardViews.*;
import org.example.View.TUI.ComponentViews.ComponentTUIView;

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
        int leftCol = getLeftColumnPosition();
        int enemyCol = getEnemyShipColumnPosition(buffer.getWidth());
        
        // Renderizza la nave del giocatore sulla sinistra
        buffer.writeString(leftCol, startY, "🚀 Your Ship (" + player.getNickname() + "):", TUIRenderer.COLOR_BRIGHT_BLUE);
        
        String[] playerShipLines = renderShipForPlayer(player).split("\n");
        for (int i = 0; i < Math.min(playerShipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(leftCol, startY + 2 + i, playerShipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza la nave del target sulla destra
        buffer.writeString(enemyCol, startY, "🎯 " + targetPlayer.getNickname() + "'s Ship:", TUIRenderer.COLOR_BRIGHT_RED);
        
        String[] targetShipLines = renderShipForPlayer(targetPlayer).split("\n");
        for (int i = 0; i < Math.min(targetShipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(enemyCol, startY + 2 + i, targetShipLines[i], TUIRenderer.COLOR_CYAN);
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

    /**
     * Renderizza la nave a sinistra, il componente preso al centro e i booked components a destra
     */
    private void renderShipAndTookComponent(TUIScreenBuffer buffer, int startY, int maxY) {
        int leftCol = getLeftColumnPosition();
        int centerCol = getCenterColumnPosition(buffer.getWidth());
        int rightCol = getRightColumnPosition(buffer.getWidth());
        
        // Ottieni le linee per il componente preso
        String[] componentLines = renderTookComponent().split("\n");

        // Ottieni le linee per i booked components
        String[] bookedLines = renderBookedComponent().split("\n");

        // Calcola le dimensioni della nave
        String[] shipLines = renderShip().split("\n");

        // Determina il numero di righe da disegnare per la sezione principale
        int maxMainLines = Math.max(shipLines.length, Math.max(componentLines.length, bookedLines.length));
        maxMainLines = Math.min(maxMainLines, maxY - startY - 4); // Lascia spazio per titoli

        // Renderizza la nave sulla sinistra
        buffer.writeString(leftCol, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);

        for (int i = 0; i < Math.min(shipLines.length, maxMainLines); i++) {
            buffer.writeString(leftCol, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza il componente al centro
        buffer.writeString(centerCol, startY, "🔧 Component in hand:", TUIRenderer.COLOR_BRIGHT_GREEN);

        for (int i = 0; i < Math.min(componentLines.length, maxMainLines); i++) {
            buffer.writeString(centerCol, startY + 2 + i, componentLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        // Renderizza i booked components a destra
        buffer.writeString(rightCol, startY, "📋 Booked Components:", TUIRenderer.COLOR_BRIGHT_PURPLE);

        for (int i = 0; i < Math.min(bookedLines.length, maxMainLines); i++) {
            buffer.writeString(rightCol, startY + 2 + i, bookedLines[i], TUIRenderer.COLOR_PURPLE);
        }

        // Renderizza gli uncovered components sotto i components in hand
        int uncoveredStartY = startY + 8; // 3 righe di spazio
        if (uncoveredStartY < maxY - 5) {
            buffer.writeString(centerCol, uncoveredStartY, "🔍 Uncovered Components:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            uncoveredStartY++;

            // Renderizza direttamente nel buffer invece di creare una stringa
            renderUncoveredComponentsDirectly(buffer, centerCol, uncoveredStartY, maxY, buffer.getWidth());
        }
    }

    /**
     * Renderizza gli uncovered components direttamente nel buffer per garantire l'allineamento corretto
     */
    private void renderUncoveredComponentsDirectly(TUIScreenBuffer buffer, int startCol, int startY, int maxY, int bufferWidth) {
        if (shipBuildingSnapshot == null) {
            buffer.writeString(startCol, startY, "Waiting for game data...", TUIRenderer.COLOR_YELLOW);
            return;
        }

        List<ComponentData> uncoveredComponents = shipBuildingSnapshot.getUncoveredComponents();

        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            buffer.writeString(startCol, startY, "No uncovered components", TUIRenderer.COLOR_YELLOW);
            return;
        }

        // Calcola dinamicamente quanti componenti possono entrare per riga
        int availableWidth = bufferWidth - startCol - 10; // Margine di sicurezza
        int fixedComponentWidth = 8; // Larghezza fissa per ogni componente
        int spaceBetweenComponents = 2; // Spazio tra i componenti
        int numberLabelWidth = 4; // Spazio per "XX: " prima di ogni componente
        
        int totalWidthPerComponent = fixedComponentWidth + spaceBetweenComponents + numberLabelWidth;
        int componentsPerRow = Math.max(1, availableWidth / totalWidthPerComponent);
        
        int totalComponents = uncoveredComponents.size();
        int numberOfRows = (int) Math.ceil((double) totalComponents / componentsPerRow);
        
        int currentY = startY;
        
        for (int rowIndex = 0; rowIndex < numberOfRows && currentY < maxY; rowIndex++) {
            int startIndex = rowIndex * componentsPerRow;
            int endIndex = Math.min(startIndex + componentsPerRow, totalComponents);
            int componentsInThisRow = endIndex - startIndex;
            
            // Renderizza i componenti di questa riga
            String[] componentRenderings = new String[componentsInThisRow];
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                componentRenderings[i] = renderComponentDataWithConnections(uncoveredComponents.get(componentIndex));
            }

            // Dividi ogni componente in linee e calcola le larghezze
            String[][] componentLines = new String[componentsInThisRow][];
            int maxLines = 0;
            int[] maxWidthPerComponent = new int[componentsInThisRow];
            
            for (int i = 0; i < componentsInThisRow; i++) {
                componentLines[i] = componentRenderings[i].split("\n");
                maxLines = Math.max(maxLines, componentLines[i].length);
                
                // Calcola la larghezza massima per questo componente
                for (String line : componentLines[i]) {
                    maxWidthPerComponent[i] = Math.max(maxWidthPerComponent[i], getVisualWidth(line));
                }
                // Assicurati che abbia almeno la larghezza minima
                maxWidthPerComponent[i] = Math.max(maxWidthPerComponent[i], fixedComponentWidth);
            }

            // Prima riga: numeri dei componenti
            if (currentY < maxY) {
                int currentCol = startCol;
                for (int i = 0; i < componentsInThisRow; i++) {
                    int componentIndex = startIndex + i;
                    String label = String.format("%2d:", componentIndex);
                    String paddedLabel = padToVisualWidth(label, maxWidthPerComponent[i]);
                    buffer.writeString(currentCol, currentY, paddedLabel, TUIRenderer.COLOR_YELLOW);
                    currentCol += maxWidthPerComponent[i] + spaceBetweenComponents;
                }
                currentY++;
            }

            // Renderizza le righe dei componenti
            for (int lineIndex = 0; lineIndex < maxLines && currentY < maxY; lineIndex++) {
                int currentCol = startCol;
                for (int compIndex = 0; compIndex < componentsInThisRow; compIndex++) {
                    String line = "";
                    if (lineIndex < componentLines[compIndex].length) {
                        line = componentLines[compIndex][lineIndex];
                    }
                    
                    // Padding per mantenere l'allineamento delle colonne
                    String paddedLine = padToVisualWidth(line, maxWidthPerComponent[compIndex]);
                    buffer.writeString(currentCol, currentY, paddedLine, TUIRenderer.COLOR_YELLOW);
                    currentCol += maxWidthPerComponent[compIndex] + spaceBetweenComponents;
                }
                currentY++;
            }
            
            // Aggiungi una riga vuota tra le righe di componenti per separazione
            if (rowIndex < numberOfRows - 1 && currentY < maxY) {
                currentY++;
            }
        }
    }

    /**
     * Renderizza un singolo componente utilizzando il polimorfismo delle ComponentViews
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
     * Renderizza un ComponentData utilizzando il polimorfismo delle ComponentViews.
     * Questo metodo sostituisce il precedente approccio manuale con la creazione automatica
     * della vista appropriata basata sul tipo di componente, garantendo consistenza 
     * nella rappresentazione grafica tra Component e ComponentData.
     */
    private String renderComponentDataWithConnections(ComponentData componentData) {
        if (componentData == null) {
            return "No component";
        }

        try {
            // Usa il polimorfismo per ottenere la vista appropriata e renderizzare il ComponentData
            ComponentTUIView view = ComponentTUIView.createViewForComponentData(componentData);
            return view.renderComponentData(componentData);
            
        } catch (Exception e) {
            System.err.println("Error rendering ComponentData: " + e.getMessage());
            return "┌───┐\n│ER │\n└───┘";
        }
    }

    /**
     * Renderizza un componente con le sue connessioni utilizzando le ComponentViews
     */
    private String renderComponentWithConnections(Component component) {
        if (component == null) {
            return "No component";
        }

        try {
            // Usa il polimorfismo per renderizzare il componente
            ComponentTUIView view = ComponentTUIView.createViewForComponent(component);
            return view.render(component);
        } catch (Exception e) {
            return "Error rendering component";
        }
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

        // Se c'è solo un componente, ritorna direttamente con padding corretto
        if (componentRenderings.length == 1) {
            String[] lines = componentRenderings[0].split("\n");
            StringBuilder sb = new StringBuilder();
            
            // Aggiungi l'etichetta "0:" sulla prima riga
            sb.append("0: ");
            if (lines.length > 0) {
                sb.append(lines[0]);
            }
            sb.append("\n");
            
            // Aggiungi il resto delle righe con padding per allineare con l'etichetta
            for (int i = 1; i < lines.length; i++) {
                sb.append("   "); // 3 spazi per allineare con "0: "
                sb.append(lines[i]);
                sb.append("\n");
            }
            
            return sb.toString();
        }

        // Dividi ogni componente in linee e calcola le larghezze massime
        String[][] componentLines = new String[componentRenderings.length][];
        int maxLines = 0;
        int[] maxWidthPerComponent = new int[componentRenderings.length];
        
        for (int i = 0; i < componentRenderings.length; i++) {
            componentLines[i] = componentRenderings[i].split("\n");
            maxLines = Math.max(maxLines, componentLines[i].length);
            
            // Calcola la larghezza massima per questo componente
            for (String line : componentLines[i]) {
                maxWidthPerComponent[i] = Math.max(maxWidthPerComponent[i], getVisualWidth(line));
            }
            // Assicurati che abbia almeno una larghezza minima
            maxWidthPerComponent[i] = Math.max(maxWidthPerComponent[i], 8);
        }

        StringBuilder sb = new StringBuilder();
        
        // Prima riga: numeri dei componenti con padding dinamico
        for (int i = 0; i < componentLines.length; i++) {
            String label = String.format("%d:", i);
            String paddedLabel = padToVisualWidth(label, maxWidthPerComponent[i]);
            sb.append(paddedLabel);
            
            if (i < componentLines.length - 1) {
                sb.append("  ");  // Spazio tra i componenti
            }
        }
        sb.append("\n");

        // Renderizza linea per linea con padding dinamico
        for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
            for (int compIndex = 0; compIndex < componentLines.length; compIndex++) {
                String line = "";
                if (lineIndex < componentLines[compIndex].length) {
                    line = componentLines[compIndex][lineIndex];
                }
                
                // Padding per mantenere l'allineamento delle colonne
                String paddedLine = padToVisualWidth(line, maxWidthPerComponent[compIndex]);
                sb.append(paddedLine);
                
                if (compIndex < componentLines.length - 1) {
                    sb.append("  ");  // Spazio tra i componenti
                }
            }
            sb.append("\n");
        }

        return sb.toString();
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

    /**
     * Renderizza in formato compatto la nave di un nemico con gestione corretta della larghezza degli emoji
     */
    private String renderCompactEnemyShip(Player enemyPlayer) {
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
     * Renderizza la nave a sinistra e le carte del deck a destra
     */
    private void renderShipAndDeckCards(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int leftCol = getLeftColumnPosition();
        int centerCol = getCenterColumnPosition(buffer.getWidth());

        // Renderizza la nave sulla sinistra
        buffer.writeString(leftCol, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);
        
        String[] shipLines = renderShip().split("\n");
        for (int i = 0; i < Math.min(shipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(leftCol, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza le carte del deck a destra
        if (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerDeckView() != null &&
            shipBuildingSnapshot.getPlayerDeckView().containsKey(player.getNickname())) {
            

            int deckIndex = shipBuildingSnapshot.getPlayerViewingDeck().get(player.getNickname());
            List<AdventureCardData> deckContent = shipBuildingSnapshot.getPlayerDeckView().get(player.getNickname());

            buffer.writeString(centerCol, startY, "🃏 Deck " + deckIndex + " Contents:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            
            if (deckContent != null && !deckContent.isEmpty()) {
                try {
                    String renderedCards = renderDeckCardsVertical(deckContent);
                    
                    // Dividi il contenuto delle carte in righe e scrivi ogni riga individualmente
                    String[] cardLines = renderedCards.split("\n");
                    int currentCardY = startY + 2;
                    
                    for (int lineIndex = 0; lineIndex < cardLines.length && currentCardY < maxY; lineIndex++) {
                        buffer.writeString(centerCol, currentCardY, cardLines[lineIndex], TUIRenderer.COLOR_WHITE);
                        currentCardY++;
                    }
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    buffer.writeString(centerCol, startY + 2, "❌ Error rendering cards", TUIRenderer.COLOR_RED);
                }
            } else {
                buffer.writeString(centerCol, startY + 2, "📭 Empty deck", TUIRenderer.COLOR_WHITE);
            }
        }
    }

    /**
     * Renderizza le carte del deck in formato orizzontale affiancato
     * Utilizza il polimorfismo con le AdventureCardTUIView per il rendering corretto di ogni tipo di carta
     */
    private String renderDeckCardsVertical(List<AdventureCardData> deckContent) {
        if (deckContent == null || deckContent.isEmpty()) {
            return "No cards available";
        }

        // Renderizza tutte le carte e dividile in righe
        String[] cardRenderings = new String[deckContent.size()];
        String[][] cardLines = new String[deckContent.size()][];
        int maxLines = 0;
        
        // Renderizza ogni carta e trova il numero massimo di righe
        for (int i = 0; i < deckContent.size(); i++) {
            AdventureCardData cardData = deckContent.get(i);
            try {
                cardRenderings[i] = renderCardWithGraphics(cardData);
                cardLines[i] = cardRenderings[i].split("\n");
                maxLines = Math.max(maxLines, cardLines[i].length);
            } catch (Exception e) {
                cardLines[i] = new String[]{"ERROR: Card " + i};
                maxLines = Math.max(maxLines, 1);
            }
        }

        StringBuilder sb = new StringBuilder();
        
        for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
            for (int cardIndex = 0; cardIndex < deckContent.size(); cardIndex++) {
                if (lineIndex < cardLines[cardIndex].length) {
                    // Assicurati che ogni riga abbia una larghezza fissa (30 caratteri per carta)
                    String line = cardLines[cardIndex][lineIndex];
                    sb.append(String.format("%-30s", line));
                } else {
                    // Riempi con spazi se la carta ha meno righe
                    sb.append(String.format("%-30s", ""));
                }
                
                if (cardIndex < deckContent.size() - 1) {
                    sb.append("  "); // Spazio tra le carte
                }
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
    
    /**
     * Renderizza una carta utilizzando le AdventureCardTUIView per avere la grafica corretta
     */
    private String renderCardWithGraphics(AdventureCardData cardData) {
        if (cardData == null) {
            return "Card not available";
        }
        
        try {
            // Crea l'AdventureCardTUIView appropriata usando reflection
            AdventureCardTUIView cardView = createAdventureCardTUIView(cardData);
            
            // Crea un mock dell'AdventureCard dai dati DTO
            AdventureCard mockCard = createAdventureCardFromData(cardData);
            
            // Usa la view per renderizzare la carta
            return cardView.renderCard(mockCard);

        } catch (Exception e) {
            System.err.println("Error rendering card: " + e.getMessage());
            return null;
        }
    }

    /**
     * Crea l'AdventureCardTUIView appropriata usando reflection per evitare switch statement
     */
    private AdventureCardTUIView createAdventureCardTUIView(AdventureCardData cardData) {
        
        try {
            String cardType = cardData.getCardType();
            String viewClassName = "org.example.View.TUI.AdventureCardViews." + cardType + "TUIView";
            
            // Casi speciali per nomi delle classi che non seguono il pattern standard
            if ("StarDust".equals(cardType)) {
                viewClassName = "org.example.View.TUI.AdventureCardViews.StardustTUIView";
            }
            
            Class<?> viewClass = Class.forName(viewClassName);
            return (AdventureCardTUIView) viewClass.getDeclaredConstructor().newInstance();

        } catch (Exception e) {
            System.err.println("Error creating AdventureCardTUIView for type: " + cardData.getCardType());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Crea un'AdventureCard mock dai dati DTO per compatibilità con le view
     */
    private AdventureCard createAdventureCardFromData(AdventureCardData cardData) {
        if (cardData == null) return new OpenSpace(0, 1);
        
        Map<String, Object> cardSpecificData = cardData.getCardSpecificData();
        
        try {
            switch (cardData.getCardType()) {
                case "AbandonedShip": {
                    Integer numNeededAstronaut = (Integer) cardSpecificData.get("numNeededAstronaut");
                    Integer reward = (Integer) cardSpecificData.get("reward");
                    Integer lostDays = (Integer) cardSpecificData.get("lostDays");
                    return new AbandonedShip(
                        numNeededAstronaut,
                        reward,
                        lostDays,
                        cardData.getId(),
                        cardData.getLevel()
                    );
                }
                case "StarDust": {
                    return new StarDust(cardData.getId(), cardData.getLevel());
                }
                case "OpenSpace": {
                    return new OpenSpace(cardData.getId(), cardData.getLevel());
                }
                case "Epidemic": {
                    return new Epidemic(cardData.getId(), cardData.getLevel());
                }
                case "AbandonedStation": {
                    Integer neededAstros = (Integer) cardSpecificData.get("neededAstros");
                    Integer lostDays = (Integer) cardSpecificData.get("lostDays");
                    List<Color> cargos = new ArrayList<>();
                    return new AbandonedStation(
                        neededAstros,
                        lostDays,
                        cargos,
                        cardData.getId(),
                        cardData.getLevel()
                    );
                }
                case "MeteorSwarm": {
                    // MeteorSwarm richiede una Deque<Meteor>, lo creo vuoto per default
                    Deque<Meteor> meteors = new LinkedList<>();
                    return new MeteorSwarm(meteors, cardData.getId(), cardData.getLevel());
                }
                case "CombatZone": {
                    // CombatZone ha un costruttore molto complesso, uso valori di default
                    return new CombatZone(
                        cardData.getId(),
                        cardData.getLevel(),
                        CombatZone.Cause.ASTRONAUT,
                        CombatZone.Effect.DAY,
                        1,
                        CombatZone.Cause.ENGINE,
                        CombatZone.Effect.CARGO,
                        1,
                        CombatZone.Cause.CANNON,
                        CombatZone.Effect.CANNONFIRE,
                        new ArrayList<>()
                    );
                }
                case "Planets": {
                    Integer numPlanets = (Integer) cardSpecificData.get("numPlanets");
                    Integer lostDays = (Integer) cardSpecificData.get("lostDays");
                    List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();
                    return new Planets(
                        numPlanets,
                        lostDays,
                        cargoForPlanet,
                        cardData.getId(),
                        cardData.getLevel()
                    );
                }
                case "Pirates": {
                    Integer cannonStrength = (Integer) cardSpecificData.get("cannonStrength");
                    Integer credit = (Integer) cardSpecificData.get("credit");
                    Integer lostDays = (Integer) cardSpecificData.get("lostDays");
                    List<CannonFire> cannonFires = new ArrayList<>();
                    return new Pirates(
                        cannonStrength,
                        credit,
                        cannonFires,
                        lostDays,
                        cardData.getId(),
                        cardData.getLevel()
                    );
                }
                case "Slavers": {
                    Integer numLostAstronauts = (Integer) cardSpecificData.get("numLostAstronauts");
                    Integer lostDays = (Integer) cardSpecificData.get("lostDays");
                    Integer credit = (Integer) cardSpecificData.get("credit");
                    Integer cannonStrength = (Integer) cardSpecificData.get("cannonStrength");
                    return new Slavers(
                        numLostAstronauts,
                        lostDays,
                        credit,
                        cannonStrength,
                        cardData.getId(),
                        cardData.getLevel()
                    );
                }
                case "Smugglers": {
                    Integer lostCargo = (Integer) cardSpecificData.get("lostCargo");
                    Integer lostDays = (Integer) cardSpecificData.get("lostDays");
                    Integer cannonStrength = (Integer) cardSpecificData.get("cannonStrength");
                    List<Color> cargo = new ArrayList<>();
                    return new Smugglers(
                        lostCargo,
                        lostDays,
                        cargo,
                        cannonStrength,
                        cardData.getId(),
                        cardData.getLevel()
                    );
                }
                default: {
                    return null;
                }
            }
        } catch (Exception e) {
            System.err.println("Error creating AdventureCard for type: " + cardData.getCardType());
            e.printStackTrace();
            return null;
        }
    }

    // Metodi helper per calcolare le posizioni delle colonne dinamicamente
    
    /**
     * Calcola la posizione della colonna sinistra (nave del giocatore)
     */
    private int getLeftColumnPosition() {
        return 4; // Posizione fissa per la colonna sinistra
    }
    
    /**
     * Calcola la posizione della colonna centrale (componenti in mano)
     */
    private int getCenterColumnPosition(int bufferWidth) {
        // Calcola dinamicamente in base alla larghezza del buffer
        // Usa circa il 40% della larghezza per la colonna centrale
        return Math.max(50, (bufferWidth * 40) / 100);
    }
    
    /**
     * Calcola la posizione della colonna destra (booked components)
     */
    private int getRightColumnPosition(int bufferWidth) {
        // Calcola dinamicamente in base alla larghezza del buffer
        // Usa circa il 70% della larghezza per la colonna destra
        return Math.max(80, (bufferWidth * 70) / 100);
    }
    
    /**
     * Calcola la posizione per la nave nemica nella visualizzazione side-by-side
     */
    private int getEnemyShipColumnPosition(int bufferWidth) {
        // Posiziona la nave nemica nella metà destra dello schermo
        return Math.max(60, bufferWidth / 2);
    }

}

