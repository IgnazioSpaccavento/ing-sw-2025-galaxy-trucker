package org.example.View.TUI.StateViews;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.BatteryComponentData;
import org.example.Network.DTO.Component.CargoHoldData;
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

/**
 * TUI view for displaying the ship building state, allowing players to construct their ship,
 * manage components, view enemy ships, and interact with decks. Shows ship status, construction progress,
 * available commands, and more.
 */
public class ShipBuildingStateTUIView implements StateTUIView {
    /**
     * The player's ship being constructed.
     */
    private final Ship ship;
    /**
     * The current game level (e.g., 1 or 2).
     */
    private final int level;
    /**
     * The game instance for accessing players and game data.
     */
    private final Game game;
    /**
     * Snapshot of the ship building state, containing construction and player status.
     */
    private ShipBuildingStateSnapshot shipBuildingSnapshot;
    /**
     * TUI view for rendering the player's ship.
     */
    private final ShipTUIView shipTUIView;

    /**
     * Constructs a ShipBuildingStateTUIView for the given game, ship, and level.
     *
     * @param game  the game instance
     * @param ship  the player's ship
     * @param level the current game level
     */
    public ShipBuildingStateTUIView(Game game, Ship ship, int level) {
        this.game = game;
        this.ship = ship;
        this.level = level;
        this.shipBuildingSnapshot = null;
        this.shipTUIView = new ShipTUIView(ship);
    }

    /**
     * Sets the game state snapshot to be used for rendering the ship building view.
     *
     * @param gameSnapshot the snapshot of the game state during the ship building phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        if (gameSnapshot != null && gameSnapshot.getShipBuildingStateSnapshot() != null) {
            this.shipBuildingSnapshot = gameSnapshot.getShipBuildingStateSnapshot();
        }
    }

    /**
     * Renders the ship building state view, including ship status, construction progress, enemy ships,
     * and available commands.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY;
        int maxY = startY + maxHeight - 1;

        
        String header = "=== SHIP CONSTRUCTION === (Level: " + level + ")";
        int headerY = currentY;
        int headerX = 2;
        buffer.writeString(headerX, headerY, header, TUIRenderer.COLOR_BRIGHT_CYAN);

        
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
                int timerX = buffer.getWidth() - timerDisplay.length() - 2; 
                if (timerX < headerX + header.length() + 4) timerX = headerX + header.length() + 4; 
                buffer.writeString(timerX, headerY, timerDisplay, color);
            }
        }
        currentY += 2;
        
        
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

        
        buffer.writeString(2, currentY, "Ship components:", TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;

        
        if (currentY < maxY) {
            int lostCount = 0;
            if (shipBuildingSnapshot != null && shipBuildingSnapshot.getPlayerShipData(player.getNickname()) != null && shipBuildingSnapshot.getPlayerShipData(player.getNickname()).getLostComponents() != null) {
                lostCount = shipBuildingSnapshot.getPlayerShipData(player.getNickname()).getLostComponents().size();
            }
            String playerInfo = String.format("Player: %s | Lost Components: %d", player.getNickname(), lostCount);
            buffer.writeString(2, currentY, playerInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY += 2;
        }

        
        boolean isViewingEnemyShip = false;
        String targetPlayerName = null;
        if (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerViewingShip() != null &&
            shipBuildingSnapshot.getPlayerViewingShip().containsKey(player.getNickname())) {
            
            isViewingEnemyShip = true;
            targetPlayerName = shipBuildingSnapshot.getPlayerViewingShip().get(player.getNickname());
        }

        if (isViewingEnemyShip && targetPlayerName != null) {
            
            renderEnemyShipView(buffer, currentY, maxY, player, targetPlayerName);
        } else {
            
            renderNormalView(buffer, currentY, maxY, player);
        }
    }

    /**
     * Renders the normal ship building view for the player, including ship, components, decks, and commands.
     *
     * @param buffer         the TUI screen buffer to render to
     * @param currentY       the current Y position for rendering
     * @param maxY           the maximum Y position for rendering
     * @param player         the player for whom the view is rendered
     */
    private void renderNormalView(TUIScreenBuffer buffer, int currentY, int maxY, Player player) {
        boolean isViewingDeck = (shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getPlayerViewingDeck() != null &&
            shipBuildingSnapshot.getPlayerViewingDeck().containsKey(player.getNickname()));

        
        boolean isPlayerReady = (shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getReadyPlayersPositions() != null &&
            shipBuildingSnapshot.getReadyPlayersPositions().containsKey(player.getNickname()));

        
        boolean isPlayerInRemoveMoment = (level == 1 && shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getPlayerRemoveMoment() != null &&
            shipBuildingSnapshot.getPlayerRemoveMoment().containsKey(player.getNickname()) &&
            shipBuildingSnapshot.getPlayerRemoveMoment().get(player.getNickname()).equals(Boolean.TRUE));

        
        boolean someoneInRemoveMode = false;
        if (level == 1 && shipBuildingSnapshot != null && shipBuildingSnapshot.getPlayerRemoveMoment() != null) {
            for (Boolean inRemoveMode : shipBuildingSnapshot.getPlayerRemoveMoment().values()) {
                if (Boolean.TRUE.equals(inRemoveMode)) {
                    someoneInRemoveMode = true;
                    break;
                }
            }
        }
        
        boolean isPlayerChoosingShipPart = (level == 2 && shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getPlayerChooseShipPart() != null &&
            shipBuildingSnapshot.getPlayerChooseShipPart().containsKey(player.getNickname()) &&
            Boolean.TRUE.equals(shipBuildingSnapshot.getPlayerChooseShipPart().get(player.getNickname())));
            
        
        if (isPlayerInRemoveMoment) {
            
            currentY += 2;
            renderRemoveComponentsMessage(buffer, currentY, maxY, player);
            return; 
        }

        
        if (someoneInRemoveMode && isPlayerReady && level == 1) {
            renderWaitingForPlayersMessage(buffer, currentY, maxY, player);
            return; 
        }

        
        if (isPlayerChoosingShipPart) {
            renderChooseShipPartsMessage(buffer, currentY, maxY, player);
            return; 
        }

        if (currentY < maxY - 15) {
            if (isViewingDeck) {
                
                renderShipAndDeckCards(buffer, currentY, maxY, player);
            } else {
                
                renderShipAndGameElements(buffer, currentY, maxY, player, isPlayerReady);
            }
            currentY += 20;
        }
        
        
        int detailsY = currentY;
        if (detailsY < maxY - 8) {
            detailsY = renderShipDetailsForPlayer(buffer, player, 2, detailsY, "Your Ship Details");
        }
        currentY = detailsY + 2;

        
        if (!isViewingDeck && currentY < maxY - 8 && game != null) {
            renderEnemyShipsList(buffer, currentY, maxY, player);
        }
    }

    /**
     * Renders the detailed view of an enemy ship for the player.
     *
     * @param buffer           the TUI screen buffer to render to
     * @param currentY         the current Y position for rendering
     * @param maxY             the maximum Y position for rendering
     * @param player           the player for whom the view is rendered
     * @param targetPlayerName the nickname of the enemy player whose ship is being viewed
     */
    private void renderEnemyShipView(TUIScreenBuffer buffer, int currentY, int maxY, Player player, String targetPlayerName) {
        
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
     * Renders the ship for a given player as a string.
     *
     * @param player the player whose ship is rendered
     * @return the rendered ship as a string
     */
    private String renderShipForPlayer(Player player) {
        if (player == null || player.getShip() == null) {
            return "Ship not available";
        }

        
        ShipTUIView tempShipView = new ShipTUIView(player.getShip());
        return tempShipView.renderShip();
    }

    /**
     * Renders the ship and game elements (components, decks, commands) for the player.
     *
     * @param buffer         the TUI screen buffer to render to
     * @param startY         the starting Y position for rendering
     * @param maxY           the maximum Y position for rendering
     * @param player         the player for whom the view is rendered
     * @param isPlayerReady  whether the player is ready
     */
    private void renderShipAndGameElements(TUIScreenBuffer buffer, int startY, int maxY, Player player, boolean isPlayerReady) {
        int leftCol = getLeftColumnPosition();

        
        String[] shipLines = renderShip().split("\n");
        int shipWidth = 0;
        for (String line : shipLines) {
            shipWidth = Math.max(shipWidth, getVisualWidth(line));
        }

        
        int centerCol = leftCol + shipWidth + 8;
        int rightCol = centerCol + 30; 
        int decksCol = rightCol + 30;  

        
        String[] componentLines, bookedLines, uncoveredLines;
        if (isPlayerReady) {
            
            componentLines = new String[]{"🏁 Construction completed!"};
            bookedLines = new String[]{"🏁 Construction completed!"};
            uncoveredLines = new String[]{"🏁 Construction completed!"};
        } else {
            
            componentLines = renderTookComponent(player).split("\n");
            bookedLines = renderBookedComponent(player).split("\n");
            uncoveredLines = renderUncoveredComponentsFromDTO(buffer.getWidth(), centerCol).split("\n");
        }

        
        int maxMainLines = Math.max(shipLines.length, Math.max(componentLines.length, bookedLines.length));
        maxMainLines = Math.min(maxMainLines, maxY - startY - 4);

        
        buffer.writeString(leftCol, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);
        for (int i = 0; i < Math.min(shipLines.length, maxMainLines); i++) {
            buffer.writeString(leftCol, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        if (!isPlayerReady) {
            
        buffer.writeString(centerCol, startY, "🔧 Component in hand:", TUIRenderer.COLOR_BRIGHT_GREEN);
        for (int i = 0; i < Math.min(componentLines.length, maxMainLines); i++) {
            buffer.writeString(centerCol, startY + 2 + i, componentLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
        }

            
        buffer.writeString(rightCol, startY, "📋 Booked Components:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        for (int i = 0; i < Math.min(bookedLines.length, maxMainLines); i++) {
            buffer.writeString(rightCol, startY + 2 + i, bookedLines[i], TUIRenderer.COLOR_PURPLE);
            }
        } else {
            
            buffer.writeString(centerCol, startY, "🏁 Ship Construction:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            buffer.writeString(centerCol, startY + 2, "✅ Completed!", TUIRenderer.COLOR_BRIGHT_GREEN);
            
            buffer.writeString(rightCol, startY, "🎯 Status:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            if (level == 2) {
                buffer.writeString(rightCol, startY + 2, "🏆 Ship finished!", TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                buffer.writeString(rightCol, startY + 2, "🚀 Ready to go!", TUIRenderer.COLOR_BRIGHT_GREEN);
            }
        }

        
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

        
        int commandsCol = decksCol + decksWidth + 8;
        int commandsRenderY = startY;
        buffer.writeString(commandsCol, commandsRenderY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        commandsRenderY += 2;

        
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty() && commandsRenderY < maxY) {
                buffer.writeString(commandsCol + 2, commandsRenderY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }

        
        if (!isPlayerReady) {
        int uncoveredStartY = startY + 8;
        if (uncoveredStartY < maxY - 5) {
            buffer.writeString(centerCol, uncoveredStartY, "🔍 Uncovered Components:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            uncoveredStartY++;
            for (int i = 0; i < uncoveredLines.length && uncoveredStartY < maxY; i++) {
                buffer.writeString(centerCol, uncoveredStartY + i, uncoveredLines[i], TUIRenderer.COLOR_YELLOW);
                }
            }
        }
    }

    /**
     * Gets a string with details for a component from its data.
     *
     * @param componentData the component data
     * @return the details string
     */
    private String getComponentDetailsFromData(ComponentData componentData) {
        if (componentData == null) return "";
        
        StringBuilder details = new StringBuilder();
        
        
        if (componentData instanceof CargoHoldData cargoData) {
            
            int size = cargoData.getCargoSize();
            if (cargoData.isSpecialCargo()) {
                details.append("Sp ");
            }
            details.append("Cap: ").append(size);

        }
        
        else if (componentData instanceof BatteryComponentData batteryData) {
            
            details.append("En: ").append(batteryData.getBatteryAvailable());
        }
        
        return details.toString();
    }

    /**
     * Renders uncovered components from the DTO as a string for display.
     *
     * @param bufferWidth the width of the buffer
     * @param centerCol   the center column for rendering
     * @return the rendered uncovered components as a string
     */
    private String renderUncoveredComponentsFromDTO(int bufferWidth, int centerCol) {
        if (shipBuildingSnapshot == null) {
            return "Waiting for game data..."; 
        }

        List<ComponentData> uncoveredComponents = shipBuildingSnapshot.getUncoveredComponents();

        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            return "No uncovered components";
        }

        StringBuilder sb = new StringBuilder();

        
        int availableWidth = bufferWidth - centerCol - 10; 
        int componentWidth = 5; 
        int spaceBetweenComponents = 4; 
        
        int totalWidthPerComponent = componentWidth + spaceBetweenComponents;
        int componentsPerRow = Math.max(1, availableWidth / totalWidthPerComponent);
        
        
        componentsPerRow = Math.min(componentsPerRow, 10);
        
        int totalComponents = uncoveredComponents.size();

        
        int numberOfRows = (int) Math.ceil((double) totalComponents / componentsPerRow);
        
        for (int rowIndex = 0; rowIndex < numberOfRows; rowIndex++) {
            int startIndex = rowIndex * componentsPerRow;
            int endIndex = Math.min(startIndex + componentsPerRow, totalComponents);
            int componentsInThisRow = endIndex - startIndex;
            
            
            String[] componentRenderings = new String[componentsInThisRow];
            String[] componentDetails = new String[componentsInThisRow];
            
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                ComponentData componentData = uncoveredComponents.get(componentIndex);
                componentRenderings[i] = renderComponentDataWithConnections(componentData);
                componentDetails[i] = getComponentDetailsFromData(componentData);
            }

            
            String[][] componentLines = new String[componentsInThisRow][];
            int maxLines = 0;
            
            for (int i = 0; i < componentsInThisRow; i++) {
                componentLines[i] = componentRenderings[i].split("\n");
                maxLines = Math.max(maxLines, componentLines[i].length);
            }

            
            for (int i = 0; i < componentsInThisRow; i++) {
                int componentIndex = startIndex + i;
                String label = String.format("%d:", componentIndex);
                
                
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

            
            for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
                for (int compIndex = 0; compIndex < componentsInThisRow; compIndex++) {
                    String line = "";
                    if (lineIndex < componentLines[compIndex].length) {
                        line = componentLines[compIndex][lineIndex];
                    }
                    
                    
                    String paddedLine = String.format("%-" + componentWidth + "s", line);
                    sb.append(paddedLine);

                    if (compIndex < componentsInThisRow - 1) {
                        sb.append(" ".repeat(spaceBetweenComponents));
                    }
                }
                sb.append("\n");
            }
            
            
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
                    
                    
                    String paddedDetail = String.format("%-" + componentWidth + "s", detail);
                    sb.append(paddedDetail);

                    if (i < componentsInThisRow - 1) {
                        sb.append(" ".repeat(spaceBetweenComponents));
                    }
                }
                sb.append("\n");
            }
            
            
            if (rowIndex < numberOfRows - 1) {
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Renders a component with its connections from its data.
     *
     * @param componentData the component data
     * @return the rendered component as a string
     */
    private String renderComponentDataWithConnections(ComponentData componentData) {
        if (componentData == null) {
            return "No component";
        }

        try {
            
            ComponentTUIView view = ComponentTUIView.createViewForComponentData(componentData);
            return view.renderComponentData(componentData);
            
        } catch (Exception e) {
            System.err.println("Error rendering ComponentData: " + e.getMessage());
            return "┌───┐\n│ER │\n└───┘";
        }
    }

    /**
     * Renders a component with its connections from the component instance.
     *
     * @param component the component instance
     * @return the rendered component as a string
     */
    private String renderComponentWithConnections(Component component) {
        if (component == null) {
            return "No component";
        }

        try {
            
            ComponentTUIView view = ComponentTUIView.createViewForComponent(component);
            return view.render(component);
        } catch (Exception e) {
            return "Error rendering component";
        }
    }

    /**
     * Renders the player's ship as a string.
     *
     * @return the rendered ship as a string
     */
    private String renderShip() {
        return shipTUIView.renderShip();
    }

    @Override
    public String getStateTitle() {
        return "🚀 BUILD YOUR SHIP 🚀";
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
                  take uncovered component <index>  - Take uncovered component
                  put component <row> <col>         - Place a component on the ship
                  shift component                   - Rotate the current component
                  leave component                   - Put in the uncovered components
                  throw component                   - Discard only if it's booked
                  pick deck <index>                 - Pick a part of the deck
                  view ship <name>                  - View enemy ship
                """;
        if (level == 2) {
            result += "finish ship <position>            - To finish in the desired rank";
            result += "choose part ship <index>          - Choose a part of the ship if is divided";

        } else {
            result += "ready                            - To confirm ship construction";
            result += "remove component <row> <col>     - To remove a wrong component after ready";
        }
        
        if (shipBuildingSnapshot != null &&
            shipBuildingSnapshot.getPlayerViewingDeck() != null &&
            shipBuildingSnapshot.getPlayerViewingDeck().containsKey("currentPlayer")) { 
            result += "leave deck                - Exit the current deck view\n";
        }
        
        return result;  
    }

    public String renderSmallDecks(int numSmallDecks) {
        StringBuilder sb = new StringBuilder();

        
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("┌─────────┐");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("│    ").append(i).append("    │");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        
        for (int i = 0; i < numSmallDecks; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        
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
        
        
        if (component instanceof Shield) {
            Shield shield = (Shield) component;
            String dir1 = getDirectionSymbol(shield.getDir1());
            String dir2 = getDirectionSymbol(shield.getDir2());
            details.append("Dir: ").append(dir1).append(",").append(dir2);
        }
        
        else if (component instanceof CargoHold) {
            CargoHold cargo = (CargoHold) component;
            if (cargo.getSpecial()) {
                details.append("Sp ");
            }
            details.append("Cap: ").append(cargo.getSize());
        }
        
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


    
    private String renderTookComponent(Player player) {
        if (player == null || player.getShip().getTookComponent() == null) {
            return "No took component";
        }
        
        Component tookComponent = player.getShip().getTookComponent();
        String componentDisplay = renderComponentWithConnections(tookComponent);
        String details = getComponentDetails(tookComponent);
        
        if (!details.isEmpty()) {
            componentDisplay += "\n" + details;
        }
        
        return componentDisplay;
    }

    
    private String renderBookedComponent(Player player) {
        if (player == null) {
            return "No booked component";
        }
        
        List<Component> bookedComponents = player.getShip().getBookedComponents();
        if (bookedComponents.isEmpty()) {
            return "No booked component";
        }

        StringBuilder result = new StringBuilder();

        
        String[] componentRenderings = new String[bookedComponents.size()];
        String[][] componentLines = new String[bookedComponents.size()][];
        int maxLines = 0;
        
        
        for (int i = 0; i < bookedComponents.size(); i++) {
            Component component = bookedComponents.get(i);
            if (component != null) {
                String componentDisplay = renderComponentWithConnections(component);
                String details = getComponentDetails(component);
                
                
                String fullDisplay = componentDisplay;
                if (!details.isEmpty()) {
                    fullDisplay += "\n" + details;
                }
                
                componentRenderings[i] = fullDisplay;
                componentLines[i] = fullDisplay.split("\n");
                maxLines = Math.max(maxLines, componentLines[i].length);
            }
        }

        
        int componentWidth = 10; 
        for (int i = 0; i < bookedComponents.size(); i++) {
            String label = String.format("%d:", i);
            int leftPadding = ((componentWidth - label.length()) / 2) - 2;
            int rightPadding = componentWidth - label.length() - leftPadding;
            String centeredLabel = " ".repeat(leftPadding) + label + " ".repeat(rightPadding);
            result.append(centeredLabel);

            if (i < bookedComponents.size() - 1) {
                result.append(" "); 
            }
        }
        result.append("\n");

        
        for (int lineIndex = 0; lineIndex < maxLines; lineIndex++) {
            for (int compIndex = 0; compIndex < bookedComponents.size(); compIndex++) {
                String line = "";
                if (componentLines[compIndex] != null && lineIndex < componentLines[compIndex].length) {
                    line = componentLines[compIndex][lineIndex];
                }
                
                
                String paddedLine = String.format("%-10s", line);
                result.append(paddedLine);

                if (compIndex < bookedComponents.size() - 1) {
                    result.append(" "); 
                }
            }
            result.append("\n");
        }
        
        return result.toString();
    }

    
    private int getVisualWidth(String text) {
        if (text == null) return 0;
        
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            if (isWideCharacter(codePoint)) {
                width += 2; 
            } else {
                width += 1; 
            }
            i += Character.charCount(codePoint);
        }
        return width;
    }

    
    private boolean isWideCharacter(int codePoint) {
        
        return (codePoint >= 0x1F300 && codePoint <= 0x1F9FF) || 
               (codePoint >= 0x1F600 && codePoint <= 0x1F64F) || 
               (codePoint >= 0x2600 && codePoint <= 0x26FF) ||   
               (codePoint >= 0x2700 && codePoint <= 0x27BF) ||   
               (codePoint >= 0xFE00 && codePoint <= 0xFE0F) ||   
               (codePoint >= 0x1F1E6 && codePoint <= 0x1F1FF);   
    }

    
    private String padToVisualWidth(String text, int targetWidth) {
        if (text == null) text = "";
        
        int currentWidth = getVisualWidth(text);
        int padding = Math.max(0, targetWidth - currentWidth);
        
        return text + " ".repeat(padding);
    }

    
    private String renderCompactEnemyShip(Player enemyPlayer) {
        if (enemyPlayer == null || enemyPlayer.getShip() == null) {
            return "Ship not available";
        }

        
        ShipTUIView tempShipView = new ShipTUIView(enemyPlayer.getShip());
        return tempShipView.renderCompactEnemyShip(enemyPlayer);
    }

    /**
     * Renders the ship and deck cards for the player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startY   the starting Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the view is rendered
     */
    private void renderShipAndDeckCards(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int leftCol = getLeftColumnPosition();
        int centerCol = getCenterColumnPosition();

        
        buffer.writeString(leftCol, startY, "🚀 Your Ship:", TUIRenderer.COLOR_BRIGHT_BLUE);
        
        String[] shipLines = shipTUIView.renderShip().split("\n");
        for (int i = 0; i < Math.min(shipLines.length, maxY - startY - 4); i++) {
            buffer.writeString(leftCol, startY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
        }

        
        if (shipBuildingSnapshot != null && 
            shipBuildingSnapshot.getPlayerDeckView() != null &&
            shipBuildingSnapshot.getPlayerDeckView().containsKey(player.getNickname())) {
            

            int deckIndex = shipBuildingSnapshot.getPlayerViewingDeck().get(player.getNickname());
            List<AdventureCardData> deckContent = shipBuildingSnapshot.getPlayerDeckView().get(player.getNickname());

            buffer.writeString(centerCol, startY, "🃏 Deck " + deckIndex + " Contents:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            
            if (deckContent != null && !deckContent.isEmpty()) {
                try {
                    String renderedCards = renderDeckCardsVertical(deckContent);
                    
                    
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
     * Renders a list of deck cards vertically as a string.
     *
     * @param deckContent the list of deck card data
     * @return the rendered deck cards as a string
     */
    private String renderDeckCardsVertical(List<AdventureCardData> deckContent) {
        if (deckContent == null || deckContent.isEmpty()) {
            return "No cards available";
        }

        
        String[] cardRenderings = new String[deckContent.size()];
        String[][] cardLines = new String[deckContent.size()][];
        int maxLines = 0;
        
        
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
                    
                    String line = cardLines[cardIndex][lineIndex];
                    sb.append(String.format("%-30s", line));
                } else {
                    
                    sb.append(String.format("%-30s", ""));
                }

                if (cardIndex < deckContent.size() - 1) {
                    sb.append("  "); 
                }
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Renders a card with graphics from its data.
     *
     * @param cardData the card data
     * @return the rendered card as a string
     */
    private String renderCardWithGraphics(AdventureCardData cardData) {
        if (cardData == null) {
            return "Card not available";
        }

        try {
            
            AdventureCardTUIView cardView = createAdventureCardTUIView(cardData);
            
            if (cardView == null) {
                return "┌────────────────────────────┐\n│         UNKNOWN CARD       │\n└────────────────────────────┘";
            }

            
            return cardView.renderCardData(cardData);

        } catch (Exception e) {
            System.err.println("Error rendering card: " + e.getMessage());
            e.printStackTrace();
            return "┌────────────────────────────┐\n│         ERROR CARD         │\n│    " + cardData.getCardType() + "    │\n└────────────────────────────┘";
        }
    }

    /**
     * Creates an AdventureCardTUIView for the given card data.
     *
     * @param cardData the card data
     * @return the AdventureCardTUIView instance, or null if not found
     */
    private AdventureCardTUIView createAdventureCardTUIView(AdventureCardData cardData) {
        
        try {
            String cardType = cardData.getCardType();
            String viewClassName = "org.example.View.TUI.AdventureCardViews." + cardType + "TUIView";
            
            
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
     * Gets the left column position for rendering.
     *
     * @return the left column position
     */
    private int getLeftColumnPosition() {
        return 4; 
    }
    
    
    /**
     * Gets the center column position for rendering.
     *
     * @return the center column position
     */
    private int getCenterColumnPosition() {
        
        return 50;
    }
    
    
    /**
     * Gets the enemy ship column position for rendering.
     *
     * @param bufferWidth the width of the buffer
     * @return the enemy ship column position
     */
    private int getEnemyShipColumnPosition(int bufferWidth) {
        
        return Math.max(60, bufferWidth / 2);
    }

    
    /**
     * Renders a list of enemy ships for the player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startY   the starting Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the view is rendered
     */
    private void renderEnemyShipsList(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int currentY = startY;
        buffer.writeString(2, currentY, "🚢 Other Players' Ships:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        try {
            List<Player> otherPlayers = new ArrayList<>();
            for (Player p : game.getConnectedPlayersList()) {
                if (!p.getNickname().equals(player.getNickname())) {
                    otherPlayers.add(p);
                }
            }

            if (otherPlayers.isEmpty()) {
                buffer.writeString(4, currentY, "No other players to display", TUIRenderer.COLOR_WHITE);
            } else {
                
                List<String[]> shipsLines = new ArrayList<>();
                int maxShipHeight = 0;
                List<String> nicknames = new ArrayList<>();
                
                for (Player otherPlayer : otherPlayers) {
                    String compactShip = renderNormalizedCompactEnemyShip(otherPlayer);
                    String[] shipLines = compactShip.split("\n");
                    shipsLines.add(shipLines);
                    maxShipHeight = Math.max(maxShipHeight, shipLines.length);
                    nicknames.add(otherPlayer.getNickname());
                }
                
                
                int maxShipWidth = 0;
                for (String[] shipLines : shipsLines) {
                    for (String line : shipLines) {
                        maxShipWidth = Math.max(maxShipWidth, getVisualWidth(line));
                    }
                }
                
                
                int maxNameWidth = 0;
                for (String name : nicknames) {
                    maxNameWidth = Math.max(maxNameWidth, getVisualWidth(name));
                }
                
                
                int columnWidth = Math.max(maxShipWidth, maxNameWidth) + 4;
                int startCol = 6;
                
                
                for (int i = 0; i < nicknames.size(); i++) {
                    String name = nicknames.get(i) + "'s ship";
                    int nameVisualWidth = getVisualWidth(name);
                    
                    
                    int shipVisualWidth = (shipsLines.get(i).length > 0) ? getVisualWidth(shipsLines.get(i)[0]) : maxShipWidth;
                    int nameStart = startCol + i * columnWidth + (shipVisualWidth - nameVisualWidth) / 2;
                    
                    buffer.writeString(nameStart, currentY, name, TUIRenderer.COLOR_BRIGHT_CYAN);
                }
                        currentY++;
                
                
                for (int line = 0; line < maxShipHeight && currentY < maxY; line++) {
                    for (int i = 0; i < shipsLines.size(); i++) {
                        String[] ship = shipsLines.get(i);
                        String shipLine = (line < ship.length) ? ship[line] : "";
                        
                        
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
     * Renders a normalized compact enemy ship for a given player as a string.
     *
     * @param enemyPlayer the enemy player
     * @return the rendered compact enemy ship as a string
     */
    private String renderNormalizedCompactEnemyShip(Player enemyPlayer) {
        if (enemyPlayer == null || enemyPlayer.getShip() == null) {
            return "Ship not available";
        }

        Ship enemyShip = enemyPlayer.getShip();
        Component[][] matrix = enemyShip.getShipMatrix();
        StringBuilder shipDisplay = new StringBuilder();

        for (int i = 5; i <= 9; i++) {
            for (int j = 4; j <= 10; j++) {
                String symbol;
                if (matrix != null && i < matrix.length && j < matrix[i].length) {
                    Component comp = matrix[i][j];
                    if (comp != null) {
                        
                        symbol = getNormalizedComponentSymbol(comp);
                    } else {
                        symbol = "⬜"; 
                    }
                } else {
                    symbol = "⬜"; 
                }
                shipDisplay.append(symbol);
                
                
                if (j < 10) {
                    shipDisplay.append(" ");
                }
            }
            shipDisplay.append("\n");
        }

        return shipDisplay.toString();
    }

    /**
     * Gets the normalized component symbol for a component.
     *
     * @param component the component
     * @return the symbol as a string
     */
    private String getNormalizedComponentSymbol(Component component) {
        if (component == null) {
            return "⬜";
        }

        String className = component.getClass().getSimpleName();
        
        return switch (className) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫"; 
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂"; 
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🪖";
            case "StructuralModules" -> "⚙️ ";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            case "Empty" -> "⬜";
            case "NotPlaceble" -> "❌";
            default -> "❓";
        };
    }

    /**
     * Renders ship details for a player at a given position.
     *
     * @param buffer the TUI screen buffer to render to
     * @param player the player whose ship details are rendered
     * @param x      the X coordinate to start rendering
     * @param y      the Y coordinate to start rendering
     * @param title  the title for the details section
     * @return the updated Y position after rendering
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

    /**
     * Renders two ships side by side with details for the player and a target player.
     *
     * @param buffer       the TUI screen buffer to render to
     * @param startY       the starting Y position for rendering
     * @param maxY         the maximum Y position for rendering
     * @param player       the player for whom the view is rendered
     * @param targetPlayer the target player whose ship is being compared
     */
    private void renderTwoShipsSideBySideWithDetails(TUIScreenBuffer buffer, int startY, int maxY, Player player, Player targetPlayer) {
        int leftCol = getLeftColumnPosition();
        int enemyCol = getEnemyShipColumnPosition(buffer.getWidth());

        
        buffer.writeString(leftCol, startY, "🚀 Your Ship (" + player.getNickname() + "):", TUIRenderer.COLOR_BRIGHT_BLUE);
        String[] playerShipLines = renderShipForPlayer(player).split("\n");
        int currentY = startY + 2;
        for (int i = 0; i < playerShipLines.length && currentY < maxY; i++) {
            buffer.writeString(leftCol, currentY++, playerShipLines[i], TUIRenderer.COLOR_WHITE);
        }
        currentY = renderShipDetailsForPlayer(buffer, player, leftCol, currentY, null);
        
        
        if (currentY < maxY - 8) {
            currentY += 1; 
            buffer.writeString(leftCol, currentY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            
            
            String[] commands = renderAvailableCommands().split("\\r?\\n");
            for (String command : commands) {
                if (!command.trim().isEmpty() && currentY < maxY) {
                    buffer.writeString(leftCol + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
                }
            }
        }

        
        buffer.writeString(enemyCol, startY, "🎯 " + targetPlayer.getNickname() + "'s Ship:", TUIRenderer.COLOR_BRIGHT_RED);
        String[] targetShipLines = renderShipForPlayer(targetPlayer).split("\n");
        int targetCurrentY = startY + 2;
        for (int i = 0; i < targetShipLines.length && targetCurrentY < maxY; i++) {
            buffer.writeString(enemyCol, targetCurrentY++, targetShipLines[i], TUIRenderer.COLOR_CYAN);
        }
        renderShipDetailsForPlayer(buffer, targetPlayer, enemyCol, targetCurrentY, null);
    }

    /**
     * Calculates the remaining time for the current timer in level 2 ship building.
     *
     * @return the remaining time in seconds
     */
    private long calculateRemainingTime() {
        if (level != 2) return 0;
        
        long remainingSeconds = 0;

        
        if (shipBuildingSnapshot.isThirdTimerStarted() && !shipBuildingSnapshot.isTimeOut()) {
            
            remainingSeconds = shipBuildingSnapshot.getThirdTimerRemainingSeconds();
        } else if (shipBuildingSnapshot.getSecondTimerRemainingSeconds() > 0) {
            
            remainingSeconds = shipBuildingSnapshot.getSecondTimerRemainingSeconds();
        } else {
            
            remainingSeconds = shipBuildingSnapshot.getFirstTimerRemainingSeconds();
        }
        
        
        remainingSeconds = Math.max(0, remainingSeconds - 1);
        
        return remainingSeconds;
    }
    
    
    /**
     * Gets the label for the currently active timer.
     *
     * @return the timer label as a string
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

    
    /**
     * Renders the message for removing components due to ship construction errors.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startY   the starting Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the view is rendered
     */
    private void renderRemoveComponentsMessage(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int centerX = buffer.getWidth() / 2;
        int centerY = (maxY + startY) / 2;
        
        
        String[] messageLines = {
            "╔══════════════════════════════════════════════╗",
            "║                                              ║",
            "║            SHIP CONSTRUCTION ERROR           ║",
            "║                                              ║",
            "║       Your ship has connection errors!       ║",
            "║     You must REMOVE the wrong components     ║",
            "║      before you can continue building.       ║",
            "║                                              ║",
            "║      Use: remove component <row> <col>       ║",
            "║                                              ║",
            "║     Check your ship and fix the errors!      ║",
            "║                                              ║",
            "╚══════════════════════════════════════════════╝"
        };
        
        
        int messageWidth = messageLines[0].length();
        int messageHeight = messageLines.length;
        int startMessageX = centerX - messageWidth / 2;
        int startMessageY = centerY - messageHeight / 2;
        
        
        startMessageX = Math.max(2, startMessageX);
        startMessageY = Math.max(startY + 2, startMessageY);
        startMessageY = Math.min(maxY - messageHeight - 2, startMessageY);
        
        
        for (int i = 0; i < messageLines.length; i++) {
            int lineY = startMessageY + i;
            if (lineY >= startY && lineY < maxY) {
                if (i == 0 || i == messageLines.length - 1) {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_RED);
                } else if (i == 2) {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_RED);
                } else if (i == 8) {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_YELLOW);
                }
            }
        }
        
        
        int shipStartY = startMessageY;
        if (shipStartY < maxY - 10) {
            buffer.writeString(2, shipStartY, "🚀 Your Ship (with errors to fix):", TUIRenderer.COLOR_BRIGHT_BLUE);
            String[] shipLines = renderShip().split("\n");
            for (int i = 0; i < Math.min(shipLines.length, maxY - shipStartY - 2); i++) {
                buffer.writeString(2, shipStartY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
        
        
        int commandsStartY = shipStartY + 15;
        if (commandsStartY < maxY - 5) {
            buffer.writeString(centerX + 10, commandsStartY, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(centerX + 12, commandsStartY + 2, "remove component <row> <col>", TUIRenderer.COLOR_GREEN);
            buffer.writeString(centerX + 12, commandsStartY + 3, "quit", TUIRenderer.COLOR_GREEN);
        }
    }

    /**
     * Renders the message for choosing ship parts after division.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startY   the starting Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the view is rendered
     */
    private void renderChooseShipPartsMessage(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        String playerNickname = player.getNickname();
        
        Map<String, List<List<List<Integer>>>> playerShipParts = null;
        if (shipBuildingSnapshot != null) {
            playerShipParts = shipBuildingSnapshot.getPlayerShipParts();
        }
        if (playerShipParts == null || !playerShipParts.containsKey(playerNickname)) {
            buffer.writeString(2, startY, "No ship parts available", TUIRenderer.COLOR_BRIGHT_RED);
            return;
        }
        List<List<List<Integer>>> parts = playerShipParts.get(playerNickname);
        if (parts == null || parts.isEmpty()) {
            buffer.writeString(2, startY, "No ship parts available", TUIRenderer.COLOR_BRIGHT_RED);
            return;
        }
        int bufferWidth = buffer.getWidth();
        int currentY = startY;
        
        String headerText = "🔥 SHIP DIVISION - Choose which part to keep! 🔥";
        int headerX = Math.max(0, (bufferWidth - getVisualWidth(headerText)) / 2);
        buffer.writeString(headerX, currentY++, headerText, TUIRenderer.COLOR_BRIGHT_YELLOW);
        
        String partsInfo = "Your ship has been divided into " + parts.size() + " parts. Use: choose part ship <index>";
        int partsX = Math.max(0, (bufferWidth - getVisualWidth(partsInfo)) / 2);
        buffer.writeString(partsX, currentY++, partsInfo, TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;
        
        String[] partColors = {
            TUIRenderer.COLOR_BRIGHT_RED,
            TUIRenderer.COLOR_BRIGHT_GREEN, 
            TUIRenderer.COLOR_BRIGHT_BLUE,
            TUIRenderer.COLOR_BRIGHT_PURPLE,
            TUIRenderer.COLOR_BRIGHT_YELLOW,
            TUIRenderer.COLOR_BRIGHT_CYAN
        };
        
        String shipTitle = "🚀 Your Ship with highlighted parts:";
        int shipTitleX = Math.max(0, (bufferWidth - getVisualWidth(shipTitle)) / 2);
        buffer.writeString(shipTitleX, currentY++, shipTitle, TUIRenderer.COLOR_BRIGHT_BLUE);
        
        Ship playerShip = player.getShip();
        if (playerShip == null) {
            buffer.writeString(4, currentY++, "❌ Ship not available", TUIRenderer.COLOR_RED);
            return;
        }
        Component[][] matrix = playerShip.getShipMatrix();
        if (matrix == null) {
            buffer.writeString(4, currentY++, "❌ Ship matrix not available", TUIRenderer.COLOR_RED);
            return;
        }
        
        Map<String, Integer> positionToPartMap = new HashMap<>();
        for (int partIndex = 0; partIndex < parts.size(); partIndex++) {
            List<List<Integer>> part = parts.get(partIndex);
            for (List<Integer> position : part) {
                if (position.size() >= 2) {
                    String posKey = position.get(0) + "," + position.get(1);
                    positionToPartMap.put(posKey, partIndex);
                }
            }
        }
        
        String[] fullShipLines = shipTUIView.renderShip().split("\n");
        int naveMaxWidth = 0;
        for (String l : fullShipLines) naveMaxWidth = Math.max(naveMaxWidth, getVisualWidth(l));
        int naveStartX = Math.max(0, (bufferWidth - naveMaxWidth) / 2);
        for (int lineIndex = 0; lineIndex < fullShipLines.length && (currentY + lineIndex) < maxY; lineIndex++) {
            String line = fullShipLines[lineIndex];
            int y = currentY + lineIndex;
            
            boolean isComponentRow = lineIndex > 0;
            if (isComponentRow && matrix != null) {
                int matrixRow = 5 + ((lineIndex - 1) / 3);
                if (matrixRow >= 5 && matrixRow <= 9) {
                    renderLineWithColorsCentered(buffer, naveStartX, y, line, matrixRow, positionToPartMap, partColors, naveMaxWidth);
                } else {
                    buffer.writeString(naveStartX, y, line, TUIRenderer.COLOR_WHITE);
                }
            } else {
                buffer.writeString(naveStartX, y, line, TUIRenderer.COLOR_WHITE);
            }
        }
        currentY += fullShipLines.length;
        currentY++;
        
        if (currentY < maxY - 8) {
            String detailsTitle = "📊 Ship Details:";
            int detailsTitleX = Math.max(0, (bufferWidth - getVisualWidth(detailsTitle)) / 2);
            buffer.writeString(detailsTitleX, currentY++, detailsTitle, TUIRenderer.COLOR_BRIGHT_YELLOW);
            ShipTUIView tempShipView = new ShipTUIView(playerShip);
            String details = tempShipView.renderCompactShipDetails();
            String[] detailLines = details.split("\n");
            for (String line : detailLines) {
                if (currentY < maxY && !line.trim().isEmpty()) {
                    int dx = Math.max(0, (bufferWidth - getVisualWidth(line)) / 2);
                    buffer.writeString(dx, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
            }
        }
        currentY++;
        
        if (currentY < maxY - parts.size() - 2) {
            String legendTitle = "🎨 Parts Legend:";
            int legendTitleX = Math.max(0, (bufferWidth - getVisualWidth(legendTitle)) / 2);
            buffer.writeString(legendTitleX, currentY++, legendTitle, TUIRenderer.COLOR_BRIGHT_WHITE);
            for (int i = 0; i < parts.size(); i++) {
                String partInfo = "  Part " + i + ": " + parts.get(i).size() + " components";
                String colorToUse = (i < partColors.length) ? partColors[i] : TUIRenderer.COLOR_WHITE;
                int px = Math.max(0, (bufferWidth - getVisualWidth(partInfo)) / 2);
                if (currentY < maxY) {
                    buffer.writeString(px, currentY++, partInfo, colorToUse);
                }
            }
        }
    }

    /**
     * Renders a line with colored components for ship part selection, centered in the buffer.
     *
     * @param buffer           the TUI screen buffer to render to
     * @param naveStartX       the X coordinate to start rendering
     * @param y                the Y coordinate to start rendering
     * @param line             the line to render
     * @param matrixRow        the matrix row corresponding to the line
     * @param positionToPartMap the map of positions to part indices
     * @param partColors       the array of color codes for parts
     * @param naveMaxWidth     the maximum width of the ship
     */
    private void renderLineWithColorsCentered(TUIScreenBuffer buffer, int naveStartX, int y, String line, int matrixRow, Map<String, Integer> positionToPartMap, String[] partColors, int naveMaxWidth) {
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            String color = TUIRenderer.COLOR_WHITE;
            if (i >= 4) {
                int adjustedIndex = i - 4;
                int matrixCol = 4 + (adjustedIndex / 5);
                if (matrixCol >= 4 && matrixCol <= 10) {
                    String posKey = matrixRow + "," + matrixCol;
                    if (positionToPartMap.containsKey(posKey)) {
                        int partIndex = positionToPartMap.get(posKey);
                        if (partIndex < partColors.length) {
                            color = partColors[partIndex];
                        }
                    }
                }
            }
            buffer.writeString(naveStartX + i, y, String.valueOf(c), color);
        }
    }

    /**
     * Renders the waiting for players message when some players are fixing ship errors.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startY   the starting Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the view is rendered
     */
    private void renderWaitingForPlayersMessage(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int centerX = buffer.getWidth() / 2;
        int centerY = (maxY + startY) / 2;
        
        
        String[] messageLines = {
            "╔══════════════════════════════════════════════╗",
            "║                                              ║",
            "║            WAITING FOR OTHER PLAYERS         ║",
            "║                                              ║",
            "║      Some players have ship errors and       ║",
            "║       are fixing their constructions.        ║",
            "║                                              ║",
            "║          Please wait for them to             ║",
            "║         finish removing components.          ║",
            "║                                              ║",
            "║     Your ship is ready and has no errors!    ║",
            "║                                              ║",
            "╚══════════════════════════════════════════════╝"
        };
        
        
        int messageWidth = messageLines[0].length();
        int messageHeight = messageLines.length;
        int startMessageX = centerX - messageWidth / 2;
        int startMessageY = centerY - messageHeight / 2;
        
        
        startMessageX = Math.max(2, startMessageX);
        startMessageY = Math.max(startY + 2, startMessageY);
        startMessageY = Math.min(maxY - messageHeight - 2, startMessageY);
        
        
        for (int i = 0; i < messageLines.length; i++) {
            int lineY = startMessageY + i;
            if (lineY >= startY && lineY < maxY) {
                if (i == 0 || i == messageLines.length - 1) {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
                } else if (i == 2) {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_YELLOW);
                } else if (i == 10) {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    
                    buffer.writeString(startMessageX, lineY, messageLines[i], TUIRenderer.COLOR_BRIGHT_WHITE);
                }
            }
        }
        
        
        int shipStartY = startMessageY + messageLines.length + 3;
        if (shipStartY < maxY - 10) {
            buffer.writeString(4, shipStartY, "🚀 Your Ship (ready and without errors):", TUIRenderer.COLOR_BRIGHT_GREEN);
            String[] shipLines = renderShip().split("\n");
            for (int i = 0; i < Math.min(shipLines.length, maxY - shipStartY - 2); i++) {
                buffer.writeString(4, shipStartY + 2 + i, shipLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
        
        
        if (shipBuildingSnapshot != null && shipBuildingSnapshot.getPlayerRemoveMoment() != null) {
            int infoY = shipStartY + 15;
            if (infoY < maxY - 3) {
                buffer.writeString(4, infoY, "🔧 Players fixing errors:", TUIRenderer.COLOR_BRIGHT_CYAN);
                infoY++;
                for (Map.Entry<String, Boolean> entry : shipBuildingSnapshot.getPlayerRemoveMoment().entrySet()) {
                    if (Boolean.TRUE.equals(entry.getValue()) && infoY < maxY) {
                        buffer.writeString(6, infoY++, "• " + entry.getKey(), TUIRenderer.COLOR_YELLOW);
                    }
                }
            }
        }
    }
}
