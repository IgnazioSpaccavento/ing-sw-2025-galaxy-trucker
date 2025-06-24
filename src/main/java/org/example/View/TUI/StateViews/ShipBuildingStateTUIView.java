package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.Epidemic;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.AdventureCard.OpenSpace;
import org.example.AdventureCard.Pirates;
import org.example.AdventureCard.Planets;
import org.example.AdventureCard.Slavers;
import org.example.AdventureCard.Smugglers;
import org.example.AdventureCard.StarDust;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.AdventureCardViews.AdventureCardTUIView;
import org.example.View.TUI.ComponentViews.ComponentTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ShipBuildingStateTUIView implements StateTUIView {
    private final Ship ship;
    private final int level;
    private final Game game;
    private ShipBuildingStateSnapshot shipBuildingSnapshot;
    private final ShipTUIView shipTUIView;

    public ShipBuildingStateTUIView(Game game, Ship ship, int level) {
        this.game = game;
        this.ship = ship;
        this.level = level;
        this.shipBuildingSnapshot = null;
        this.shipTUIView = new ShipTUIView(ship);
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
        String header = "=== SHIP CONSTRUCTION === (Level: " + level + ")";
        int headerY = currentY;
        int headerX = 2;
        buffer.writeString(headerX, headerY, header, TUIRenderer.COLOR_BRIGHT_CYAN);

        // Timer display per livello 2 - IN ALTO A DESTRA SULLA STESSA RIGA DELL'HEADER
        if (level == 2 && shipBuildingSnapshot != null) {
            long remainingSeconds = calculateRemainingTime();
            if (remainingSeconds > 0) {
                String timerLabel = getActiveTimerLabel();
                long minutes = remainingSeconds / 60;
                long seconds = remainingSeconds % 60;
                String timeString = String.format("%02d:%02d", minutes, seconds);
                String timerDisplay = timerLabel + " " + timeString;
                String color;
                if (remainingSeconds <= 10) {
                    color = TUIRenderer.COLOR_RED;
                } else if (remainingSeconds <= 30) {
                    color = TUIRenderer.COLOR_YELLOW;
                } else {
                    color = TUIRenderer.COLOR_GREEN;
                }
                int timerX = buffer.getWidth() - timerDisplay.length() - 2; // Allineato a destra con margine
                if (timerX < headerX + header.length() + 4) timerX = headerX + header.length() + 4; // Evita sovrapposizione con header
                buffer.writeString(timerX, headerY, timerDisplay, color);
            }
        }
        currentY += 2;
        
        // Players Ready con dettagli dei giocatori e le loro posizioni
        StringBuilder readyMessage = new StringBuilder();
        
        if (shipBuildingSnapshot != null && shipBuildingSnapshot.getReadyPlayersPositions() != null) {
            Map<String, Integer> readyPlayersMap = shipBuildingSnapshot.getReadyPlayersPositions();
            int totalPlayers = game.getNumPlayers();
            
            readyMessage.append("Players Ready: ").append(readyPlayersMap.size()).append("/").append(totalPlayers);
            
            if (!readyPlayersMap.isEmpty()) {
                readyMessage.append(" - Ready: ");
                List<String> readyPlayersList = new ArrayList<>();
                
                int position = 0;
                for (Map.Entry<String, Integer> entry : readyPlayersMap.entrySet()) {
                    String playerName = entry.getKey();
                    position++;
                    readyPlayersList.add(playerName + " (pos " + position + ")");
                    
                }
                
                readyMessage.append(String.join(", ", readyPlayersList));
            }
        } else {
            readyMessage.append("Players Ready: N/A");
        }
        
        buffer.writeString(2, currentY, readyMessage.toString(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY += 2;

        // Components section
        buffer.writeString(2, currentY, "Ship components:", TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;

        // Informazioni del giocatore
        if (currentY < maxY) {
            int lostCount = 0;
            if (shipBuildingSnapshot != null && shipBuildingSnapshot.getPlayerShipData(player.getNickname()) != null && shipBuildingSnapshot.getPlayerShipData(player.getNickname()).getLostComponents() != null) {
                lostCount = shipBuildingSnapshot.getPlayerShipData(player.getNickname()).getLostComponents().size();
            }
            String playerInfo = String.format("Player: %s | Lost Components: %d", player.getNickname(), lostCount);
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
        boolean isViewingDeck = (shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getPlayerViewingDeck() != null &&
            shipBuildingSnapshot.getPlayerViewingDeck().containsKey(player.getNickname()));

        if (currentY < maxY - 15) {
            if (isViewingDeck) {
                // Modalità visualizzazione deck: nave a sinistra, carte a destra
                renderShipAndDeckCards(buffer, currentY, maxY, player);
            } else {
                // Modalità normale: nave, componente preso, booked components e deck
                renderShipAndGameElements(buffer, currentY, maxY, player);
            }
            currentY += 20;
        }
        
        // Render player ship details, always visible in this view
        int detailsY = currentY;
        if (detailsY < maxY - 8) {
            detailsY = renderShipDetailsForPlayer(buffer, player, 2, detailsY, "Your Ship Details");
        }
        currentY = detailsY + 2;

        // Enemy Ships section - mostra solo se non si sta visualizzando un deck
        if (!isViewingDeck && currentY < maxY - 8 && game != null) {
            renderEnemyShipsList(buffer, currentY, maxY, player);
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

        buffer.writeString(2, currentY, "🔍 DETAILED VIEW - " + targetPlayerName + "'s Ship", TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY += 2;

        if (currentY < maxY - 15) {
            renderTwoShipsSideBySideWithDetails(buffer, currentY, maxY, player, targetPlayer);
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

        String[] playerShipLines = renderShip().split("\n");
        for (int i = 0; i < Math.min(playerShipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(leftCol, startY + 2 + i, playerShipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza la nave del target sulla destra
        buffer.writeString(enemyCol, startY, "🎯 " + targetPlayer.getNickname() + "'s Ship:", TUIRenderer.COLOR_BRIGHT_RED);

        String[] targetShipLines = renderShip().split("\n");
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

        // Crea una ShipTUIView temporanea per il giocatore specificato
        ShipTUIView tempShipView = new ShipTUIView(player.getShip());
        return tempShipView.renderShip();
    }

    /**
     * Renderizza la nave, i componenti e i deck in colonne separate.
     */
    private void renderShipAndGameElements(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int leftCol = getLeftColumnPosition();

        // Ottieni le linee per la nave e calcola la sua larghezza
        String[] shipLines = renderShip().split("\n");
        int shipWidth = 0;
        for (String line : shipLines) {
            shipWidth = Math.max(shipWidth, getVisualWidth(line));
        }

        // Calcola le posizioni delle colonne dinamicamente
        int centerCol = leftCol + shipWidth + 8;
        int rightCol = centerCol + 30; // Larghezza fissa per component in hand
        int decksCol = rightCol + 30;  // Larghezza fissa per booked component

        // Ottieni le linee per gli altri elementi
        String[] componentLines = renderTookComponent(player).split("\n");
        String[] bookedLines = renderBookedComponent(player).split("\n");
        String[] uncoveredLines = renderUncoveredComponentsFromDTO(buffer.getWidth(), centerCol).split("\n");

        // Determina il numero massimo di righe per le colonne principali
        int maxMainLines = Math.max(shipLines.length, Math.max(componentLines.length, bookedLines.length));
        maxMainLines = Math.min(maxMainLines, maxY - startY - 4);

        // Renderizza la nave (Colonna 1)
        buffer.writeString(leftCol, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);
        for (int i = 0; i < Math.min(shipLines.length, maxMainLines); i++) {
            buffer.writeString(leftCol, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        // Renderizza il componente in mano (Colonna 2)
        buffer.writeString(centerCol, startY, "🔧 Component in hand:", TUIRenderer.COLOR_BRIGHT_GREEN);
        for (int i = 0; i < Math.min(componentLines.length, maxMainLines); i++) {
            buffer.writeString(centerCol, startY + 2 + i, componentLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        // Renderizza i booked components (Colonna 3)
        buffer.writeString(rightCol, startY, "📋 Booked Components:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        for (int i = 0; i < Math.min(bookedLines.length, maxMainLines); i++) {
            buffer.writeString(rightCol, startY + 2 + i, bookedLines[i], TUIRenderer.COLOR_PURPLE);
        }

        // Renderizza i Decks (Colonna 4)
        buffer.writeString(decksCol, startY, "📦 Small Decks Available:", TUIRenderer.COLOR_YELLOW);
        int deckRenderY = startY + 2;

        int smallDecksCount = (shipBuildingSnapshot != null && shipBuildingSnapshot.getSmallDecksCount() != null)
                            ? shipBuildingSnapshot.getSmallDecksCount().size() : 4;
        String[] deckLines = renderSmallDecks(smallDecksCount).split("\n");
        int decksWidth = 0;
        for (String line : deckLines) {
            decksWidth = Math.max(decksWidth, getVisualWidth(line));
            if (deckRenderY >= maxY) break;
            buffer.writeString(decksCol, deckRenderY++, line, TUIRenderer.COLOR_CYAN);
        }

        // Mostra i deck occupati
        if (shipBuildingSnapshot != null && shipBuildingSnapshot.getDeckOwners() != null) {
            Map<Integer, String> deckOwners = shipBuildingSnapshot.getDeckOwners();
            if (!deckOwners.isEmpty()) {
                deckRenderY++;
                buffer.writeString(decksCol, deckRenderY++, "🔒 Decks in use:", TUIRenderer.COLOR_RED);
                for (Map.Entry<Integer, String> entry : deckOwners.entrySet()) {
                    if (deckRenderY >= maxY) break;
                    String ownerLine = "Deck " + entry.getKey() + " - " + entry.getValue();
                    buffer.writeString(decksCol + 2, deckRenderY++, ownerLine, TUIRenderer.COLOR_RED);
                    decksWidth = Math.max(decksWidth, getVisualWidth(ownerLine) + 2);
                }
            }
        }

        // Renderizza i Comandi (Colonna 5)
        int commandsCol = decksCol + decksWidth + 8;
        int commandsRenderY = startY;
        buffer.writeString(commandsCol, commandsRenderY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        commandsRenderY += 2;

        // Usa la lista completa dei comandi da renderAvailableCommands()
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty() && commandsRenderY < maxY) {
                buffer.writeString(commandsCol + 2, commandsRenderY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }

        // Renderizza gli uncovered components sotto il componente in mano
        int uncoveredStartY = startY + 8;
        if (uncoveredStartY < maxY - 5) {
            buffer.writeString(centerCol, uncoveredStartY, "🔍 Uncovered Components:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            uncoveredStartY++;
            for (int i = 0; i < uncoveredLines.length && uncoveredStartY < maxY; i++) {
                buffer.writeString(centerCol, uncoveredStartY + i, uncoveredLines[i], TUIRenderer.COLOR_YELLOW);
            }
        }
    }

    /**
     * Ottiene i dettagli abbreviati di un ComponentData
     */
    private String getComponentDetailsFromData(ComponentData componentData) {
        if (componentData == null) return "";
        
        StringBuilder details = new StringBuilder();
        
        // Shield details - ShieldData non ha campi specifici, le direzioni sono nelle connessioni
        if (componentData instanceof org.example.Network.DTO.Component.ShieldData) {
            // Per gli shield, non abbiamo le direzioni specifiche nei DTO, quindi saltiamo
            details.append("Shield");
        }
        // CargoHold details  
        else if (componentData instanceof org.example.Network.DTO.Component.CargoHoldData) {
            org.example.Network.DTO.Component.CargoHoldData cargoData = 
                (org.example.Network.DTO.Component.CargoHoldData) componentData;
            
            int size = cargoData.getCargoSize();
            int occupied = cargoData.getCargoColors().size();
            if (cargoData.isSpecialCargo()) {
                details.append("Sp ");
            }
            details.append("Cap: ").append(size);

        }
        // Battery details
        else if (componentData instanceof org.example.Network.DTO.Component.BatteryComponentData) {
            org.example.Network.DTO.Component.BatteryComponentData batteryData = 
                (org.example.Network.DTO.Component.BatteryComponentData) componentData;
            
            details.append("En: ").append(batteryData.getBatteryAvailable());
        }
        
        return details.toString();
    }

    /**
     * Renderizza gli uncovered components utilizzando i DTO
     */
    private String renderUncoveredComponentsFromDTO(int bufferWidth, int centerCol) {
        if (shipBuildingSnapshot == null) {
            return "Waiting for game data..."; // Messaggio più user-friendly
        }

        List<ComponentData> uncoveredComponents = shipBuildingSnapshot.getUncoveredComponents();

        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            return "No uncovered components";
        }

        StringBuilder sb = new StringBuilder();

        // Calcola dinamicamente quanti componenti possono entrare per riga
        int availableWidth = bufferWidth - centerCol - 10; // Margine di sicurezza
        int componentWidth = 5; // Larghezza standard di un componente (┌─┬─┐)
        int spaceBetweenComponents = 4; // Spazio tra i componenti
        
        int totalWidthPerComponent = componentWidth + spaceBetweenComponents;
        int componentsPerRow = Math.max(1, availableWidth / totalWidthPerComponent);
        
        int totalComponents = uncoveredComponents.size();

        // Calcola quante righe servono
        int numberOfRows = (int) Math.ceil((double) totalComponents / componentsPerRow);
        
        for (int rowIndex = 0; rowIndex < numberOfRows; rowIndex++) {
            int startIndex = rowIndex * componentsPerRow;
            int endIndex = Math.min(startIndex + componentsPerRow, totalComponents);
            int componentsInThisRow = endIndex - startIndex;
            
            // Renderizza i componenti di questa riga
            String[] componentRenderings = new String[componentsInThisRow];
            String[] componentDetails = new String[componentsInThisRow];
            
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                ComponentData componentData = uncoveredComponents.get(componentIndex);
                componentRenderings[i] = renderComponentDataWithConnections(componentData);
                componentDetails[i] = getComponentDetailsFromData(componentData);
            }

            // Dividi ogni componente in linee
            String[][] componentLines = new String[componentsInThisRow][];
            int maxLines = 0;
            
            for (int i = 0; i < componentsInThisRow; i++) {
                componentLines[i] = componentRenderings[i].split("\n");
                maxLines = Math.max(maxLines, componentLines[i].length);
            }

            // Prima riga: numeri dei componenti centrati sopra ogni componente
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                String label = String.format("%d:", componentIndex);
                
                // Centra il numero sopra il componente (larghezza fissa di 5 caratteri)
                int labelWidth = label.length();
                int leftPadding = Math.max(0, (componentWidth - labelWidth) / 2);
                int rightPadding = componentWidth - labelWidth - leftPadding;
                
                String centeredLabel = " ".repeat(leftPadding) + label + " ".repeat(rightPadding);
                sb.append(centeredLabel);

                if (i < componentsInThisRow - 1) {
                    sb.append(" ".repeat(spaceBetweenComponents));
                }
            }
            sb.append("\n");

            // Renderizza linea per linea per questa riga (componenti)
            for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
                for (int compIndex = 0; compIndex < componentsInThisRow; compIndex++) {
                    String line = "";
                    if (lineIndex < componentLines[compIndex].length) {
                        line = componentLines[compIndex][lineIndex];
                    }
                    
                    // Assicurati che ogni linea abbia la larghezza corretta
                    String paddedLine = String.format("%-" + componentWidth + "s", line);
                    sb.append(paddedLine);

                    if (compIndex < componentsInThisRow - 1) {
                        sb.append(" ".repeat(spaceBetweenComponents));
                    }
                }
                sb.append("\n");
            }
            
            // Aggiungi i dettagli se presenti
            boolean hasDetails = false;
            for (String detail : componentDetails) {
                if (!detail.isEmpty()) {
                    hasDetails = true;
                    break;
                }
            }
            
            if (hasDetails) {
                for (int i = 0; i < componentsInThisRow; i++) {
                    String detail = componentDetails[i];
                    if (detail.isEmpty()) {
                        detail = "";
                    }
                    
                    // Centra i dettagli sotto ogni componente
                    String paddedDetail = String.format("%-" + componentWidth + "s", detail);
                    sb.append(paddedDetail);

                    if (i < componentsInThisRow - 1) {
                        sb.append(" ".repeat(spaceBetweenComponents));
                    }
                }
                sb.append("\n");
            }
            
            // Aggiungi una riga vuota tra le righe di componenti per separazione
            if (rowIndex < numberOfRows - 1) {
                sb.append("\n");
            }
        }

        return sb.toString();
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
        return shipTUIView.renderShip();
    }

    @Override
    public String getStateTitle() {
        return "🚀 SHIP CONSTRUCTION - Build your ship! 🚀";
    }

    public String renderInstructions() {
        return "Ship Building State!";
    }

    @Override
    public String renderAvailableCommands() {
        String result = """
                  quit                              - Exit the game
                  take component                    - Take a component from the deck
                  book component                    - Book a component
                  take booked component <index>     - Get a reserved component
                  put component <row> <col>         - Place a component on the ship
                  shift component                   - Rotate the current component
                  leave component                   - Leave it in the uncovered components
                  throw component                   - Discard it only if it's booke
                  choose part ship <index>          - Choose a part of the ship
                """;
        if (level == 2) {
            result += "finish ship <position>            - To finish the ship in the position that you want";
        } else {
            result += "ready                            - To report that you have finished building the ship";
        }
        // Controlla se il giocatore sta visualizzando un deck
        if (shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getPlayerViewingDeck() != null &&
            shipBuildingSnapshot.getPlayerViewingDeck().containsKey("currentPlayer")) { // Placeholder per il nickname del giocatore
            result += "leave deck                - Exit the current deck view\n";
        }
        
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

    private String getComponentDetails(Component component) {
        if (component == null) return "";
        
        StringBuilder details = new StringBuilder();
        
        // Shield details
        if (component instanceof Shield) {
            Shield shield = (Shield) component;
            String dir1 = getDirectionSymbol(shield.getDir1());
            String dir2 = getDirectionSymbol(shield.getDir2());
            details.append("Dir: ").append(dir1).append(",").append(dir2);
        }
        // CargoHold details
        else if (component instanceof CargoHold) {
            CargoHold cargo = (CargoHold) component;
            if (cargo.getSpecial()) {
                details.append("Sp ");
            }
            details.append("Cap: ").append(cargo.getSize());
        }
        // Battery details
        else if (component instanceof BatteryComponent) {
            BatteryComponent battery = (BatteryComponent) component;
            details.append("En: ").append(battery.getAvailability());
        }
        
        return details.toString();
    }
    
    private String getDirectionSymbol(int direction) {
        switch (direction) {
            case 0: return "N";
            case 1: return "E";
            case 2: return "S";
            case 3: return "W";
            default: return "?";
        }
    }

    /**
     * Renders the component currently in the player's hand
     */
    private String renderTookComponent(Player player) {
        if (player == null || player.getShip().getTookComponent() == null) {
            return "Nessun componente in mano";
        }
        
        Component tookComponent = player.getShip().getTookComponent();
        String componentDisplay = renderComponentWithConnections(tookComponent);
        String details = getComponentDetails(tookComponent);
        
        if (!details.isEmpty()) {
            componentDisplay += "\n" + details;
        }
        
        return componentDisplay;
    }

    /**
     * Renders booked components with their details e mostra l'indice.
     */
    private String renderBookedComponent(Player player) {
        if (player == null) {
            return "Nessun componente prenotato";
        }
        
        List<Component> bookedComponents = player.getShip().getBookedComponents();
        if (bookedComponents.isEmpty()) {
            return "Nessun componente prenotato";
        }

        StringBuilder result = new StringBuilder();

        // Renderizza ogni componente verticalmente, aggiungendo l'indice
        for (int i = 0; i < bookedComponents.size(); i++) {
            Component component = bookedComponents.get(i);
            if (component != null) {
                String componentDisplay = renderComponentWithConnections(component);
                String details = getComponentDetails(component);
                // Aggiungi l'indice prima del componente
                result.append(i).append(":\n");
                result.append(componentDisplay);
                
                if (!details.isEmpty()) {
                    result.append("\n").append(details);
                }
                
                // Aggiungi una riga vuota tra i componenti (eccetto l'ultimo)
                if (i < bookedComponents.size() - 1) {
                    result.append("\n\n");
                }
            }
        }
        
        return result.toString();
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
        if (enemyPlayer == null || enemyPlayer.getShip() == null) {
            return "Ship not available";
        }

        // Usa il metodo di ShipTUIView per renderizzare la nave nemica
        ShipTUIView tempShipView = new ShipTUIView(enemyPlayer.getShip());
        return tempShipView.renderCompactEnemyShip(enemyPlayer);
    }

    /**
     * Renderizza la nave a sinistra e le carte del deck a destra
     */
    private void renderShipAndDeckCards(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int leftCol = getLeftColumnPosition();
        int centerCol = getCenterColumnPosition(buffer.getWidth());

        // Renderizza la nave sulla sinistra
        buffer.writeString(leftCol, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);
        
        String[] shipLines = shipTUIView.renderShip().split("\n");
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
            
            if (cardView == null) {
                return "┌────────────────────────────┐\n│         UNKNOWN CARD       │\n└────────────────────────────┘";
            }

            // Usa direttamente il nuovo metodo renderCardData
            return cardView.renderCardData(cardData);

        } catch (Exception e) {
            System.err.println("Error rendering card: " + e.getMessage());
            e.printStackTrace();
            return "┌────────────────────────────┐\n│         ERROR CARD         │\n│    " + cardData.getCardType() + "    │\n└────────────────────────────┘";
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
        // Questa funzione non è più necessaria per il calcolo dinamico, ma la lascio per compatibilità
        return 50;
    }
    
    /**
     * Calcola la posizione per la nave nemica nella visualizzazione side-by-side
     */
    private int getEnemyShipColumnPosition(int bufferWidth) {
        // Posiziona la nave nemica nella metà destra dello schermo
        return Math.max(60, bufferWidth / 2);
    }

    /**
     * Renders a list of enemy ships affiancate orizzontalmente.
     */
    private void renderEnemyShipsList(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int currentY = startY;
        buffer.writeString(2, currentY, "🚢 Other Players' Ships:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        try {
            List<Player> otherPlayers = new java.util.ArrayList<>();
            for (Player p : game.getConnectedPlayersList()) {
                if (!p.getNickname().equals(player.getNickname())) {
                    otherPlayers.add(p);
                }
            }

            if (otherPlayers.isEmpty()) {
                buffer.writeString(4, currentY, "No other players to display", TUIRenderer.COLOR_WHITE);
            } else {
                // Ottieni le ShipTUIView e le stringhe delle navi
                List<String[]> shipsLines = new java.util.ArrayList<>();
                int maxShipHeight = 0;
                List<String> nicknames = new java.util.ArrayList<>();
                
                for (Player otherPlayer : otherPlayers) {
                    ShipTUIView tempShipView = new ShipTUIView(otherPlayer.getShip());
                    String compactShip = tempShipView.renderCompactEnemyShip(otherPlayer);
                    String[] shipLines = compactShip.split("\n");
                    shipsLines.add(shipLines);
                    maxShipHeight = Math.max(maxShipHeight, shipLines.length);
                    nicknames.add(otherPlayer.getNickname());
                }
                
                // Calcola la larghezza massima visiva tra tutte le navi per avere colonne uniformi
                int maxVisualWidth = 0;
                for (String[] shipLines : shipsLines) {
                    for (String line : shipLines) {
                        maxVisualWidth = Math.max(maxVisualWidth, getVisualWidth(line));
                    }
                }
                
                // Calcola anche la larghezza massima dei nickname
                for (String name : nicknames) {
                    maxVisualWidth = Math.max(maxVisualWidth, getVisualWidth(name));
                }
                
                // Usa una larghezza fissa per ogni colonna (larghezza massima + margine)
                int columnWidth = maxVisualWidth + 4; // 4 spazi di margine
                int startCol = 6;
                
                // Stampa i nickname sopra ogni nave, centrati nella loro colonna
                for (int i = 0; i < nicknames.size(); i++) {
                    String name = nicknames.get(i);
                    int nameVisualWidth = getVisualWidth(name);
                    int nameStart = startCol + i * columnWidth + (columnWidth - nameVisualWidth) / 2;
                    buffer.writeString(nameStart, currentY, name, TUIRenderer.COLOR_BRIGHT_CYAN);
                }
                currentY++;
                
                // Stampa le navi riga per riga, allineate in colonne uniformi
                for (int line = 0; line < maxShipHeight && currentY < maxY; line++) {
                    for (int i = 0; i < shipsLines.size(); i++) {
                        String[] ship = shipsLines.get(i);
                        String shipLine = (line < ship.length) ? ship[line] : "";
                        
                        // Posiziona ogni riga della nave nella sua colonna fissa
                        int colStart = startCol + i * columnWidth;
                        buffer.writeString(colStart, currentY, shipLine, TUIRenderer.COLOR_CYAN);
                    }
                    currentY++;
                }
            }
        } catch (Exception e) {
            buffer.writeString(4, currentY, "Error displaying enemy ships: " + e.getMessage(), TUIRenderer.COLOR_RED);
        }
    }

    /**
     * Renders the compact details of a specific player's ship.
     * @return The new Y position after rendering.
     */
    private int renderShipDetailsForPlayer(TUIScreenBuffer buffer, Player player, int x, int y, String title) {
        int currentY = y;
        ShipTUIView view = new ShipTUIView(player.getShip());
        String details = view.renderCompactShipDetails();
        String[] lines = details.split("\n");

        if (title != null && !title.isEmpty()) {
            buffer.writeString(x, currentY, "📊 " + title + ":", TUIRenderer.COLOR_BRIGHT_YELLOW);
            currentY++;
        }

        for (String line : lines) {
            if (currentY >= buffer.getHeight()) break;
            buffer.writeString(x + 2, currentY, line, TUIRenderer.COLOR_WHITE);
            currentY++;
        }
        return currentY;
    }

    private void renderTwoShipsSideBySideWithDetails(TUIScreenBuffer buffer, int startY, int maxY, Player player, Player targetPlayer) {
        int leftCol = getLeftColumnPosition();
        int enemyCol = getEnemyShipColumnPosition(buffer.getWidth());

        // Render player's ship and its details
        buffer.writeString(leftCol, startY, "🚀 Your Ship (" + player.getNickname() + "):", TUIRenderer.COLOR_BRIGHT_BLUE);
        String[] playerShipLines = renderShipForPlayer(player).split("\n");
        int currentY = startY + 2;
        for (int i = 0; i < playerShipLines.length && currentY < maxY; i++) {
            buffer.writeString(leftCol, currentY++, playerShipLines[i], TUIRenderer.COLOR_WHITE);
        }
        currentY = renderShipDetailsForPlayer(buffer, player, leftCol, currentY, null);
        
        // Aggiungi i comandi sotto i dettagli della propria nave
        if (currentY < maxY - 8) {
            currentY += 1; // Spazio di separazione
            buffer.writeString(leftCol, currentY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            
            // Usa la lista completa dei comandi da renderAvailableCommands()
            String[] commands = renderAvailableCommands().split("\\r?\\n");
            for (String command : commands) {
                if (!command.trim().isEmpty() && currentY < maxY) {
                    buffer.writeString(leftCol + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
                }
            }
        }

        // Render target's ship and its details
        buffer.writeString(enemyCol, startY, "🎯 " + targetPlayer.getNickname() + "'s Ship:", TUIRenderer.COLOR_BRIGHT_RED);
        String[] targetShipLines = renderShipForPlayer(targetPlayer).split("\n");
        int targetCurrentY = startY + 2;
        for (int i = 0; i < targetShipLines.length && targetCurrentY < maxY; i++) {
            buffer.writeString(enemyCol, targetCurrentY++, targetShipLines[i], TUIRenderer.COLOR_CYAN);
        }
        renderShipDetailsForPlayer(buffer, targetPlayer, enemyCol, targetCurrentY, null);
    }

    /**
     * Calcola il tempo rimanente in tempo reale
     */
    private long calculateRemainingTime() {
        if (level != 2) return 0;
        
        long remainingSeconds = 0;

        // Logica corretta per determinare quale timer è attualmente attivo
        if (shipBuildingSnapshot.isThirdTimerStarted() && !shipBuildingSnapshot.isTimeOut()) {
            // Terzo timer attivo
            remainingSeconds = shipBuildingSnapshot.getThirdTimerRemainingSeconds();
        } else if (shipBuildingSnapshot.getSecondTimerRemainingSeconds() > 0) {
            // Secondo timer attivo (ha un valore > 0)
            remainingSeconds = shipBuildingSnapshot.getSecondTimerRemainingSeconds();
        } else {
            // Primo timer attivo (default)
            remainingSeconds = shipBuildingSnapshot.getFirstTimerRemainingSeconds();
        }
        
        // Applica una correzione per il tempo trascorso (circa 0.5 secondi)
        remainingSeconds = Math.max(0, remainingSeconds - 1);
        
        return remainingSeconds;
    }
    
    /**
     * Ottiene l'etichetta del timer attualmente attivo
     */
    private String getActiveTimerLabel() {
        if (shipBuildingSnapshot.isThirdTimerStarted() && !shipBuildingSnapshot.isTimeOut()) {
            return "⏳ Third Timer:";
        } else if (shipBuildingSnapshot.getSecondTimerRemainingSeconds() > 0) {
            return "⏳ Second Timer:";
        } else {
            return "⏳ First Timer:";
        }
    }
}

