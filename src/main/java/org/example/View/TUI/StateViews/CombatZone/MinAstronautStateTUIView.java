package org.example.View.TUI.StateViews.CombatZone;

import java.util.List;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for the "Minimum Astronaut" state in the Combat Zone.
 * <p>
 * This class is responsible for rendering the state where the player with the fewest astronauts is automatically selected for a zone-specific action.
 * It displays the player's ship, the selected player, readiness status, the combat zone card, and available commands.
 * </p>
 */
public class MinAstronautStateTUIView implements StateTUIView {
    
    private GameStateSnapshot gameSnapshot;
    
    /**
     * Constructs a new MinAstronautStateTUIView with no initial game snapshot.
     */
    public MinAstronautStateTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the current game state snapshot to be rendered.
     *
     * @param gameSnapshot the current {@link GameStateSnapshot} containing all relevant game data
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the Minimum Astronaut state to the provided TUI screen buffer.
     *
     * @param buffer   the {@link TUIScreenBuffer} to render to
     * @param player   the current {@link Player} viewing the state
     * @param startY   the starting Y coordinate for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY, "Error: game snapshot not available", TUIRenderer.COLOR_RED);
            return;
        }

        int maxY = startY + maxHeight - 5;

        int leftColumnStart = 2;
        int leftColumnWidth = 35;
        int centerColumnStart = leftColumnStart + leftColumnWidth + 4;
        int centerColumnWidth = 50;
        int rightColumnStart = centerColumnStart + centerColumnWidth + 20;
        int rightColumnWidth = 45;
        
        int currentY = startY + 1;
        
    
        renderShip(buffer, player, leftColumnStart, currentY, leftColumnWidth);
        
    
        renderCentralContent(buffer, centerColumnStart, currentY, centerColumnWidth);
        
    
        renderCard(buffer, rightColumnStart, currentY, rightColumnWidth, maxHeight - currentY - 5);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, buffer.getWidth(), maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, buffer.getWidth(), maxY);
    }
    
    /**
     * Renders the player's ship and its details in the left column.
     *
     * @param buffer the TUI screen buffer to render to
     * @param player the current player
     * @param startX the starting X coordinate
     * @param startY the starting Y coordinate
     * @param width  the maximum width for rendering
     */
    private void renderShip(TUIScreenBuffer buffer, Player player, int startX, int startY, int width) {
        if (player != null && player.getShip() != null) {
            buffer.writeString(startX, startY, "🚀 YOUR SHIP:", TUIRenderer.COLOR_BRIGHT_CYAN);
            
            ShipTUIView shipView = new ShipTUIView(player.getShip());
            String shipDisplay = shipView.renderShip();
            String[] shipLines = shipDisplay.split("\n");
            
            int currentY = startY + 2;
            for (String line : shipLines) {
                if (line.length() > width) {
                    line = line.substring(0, width - 3) + "...";
                }
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
            }
            
        
            currentY += 2;
            buffer.writeString(startX, currentY++, "📊 SHIP DETAILS:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            String shipDetails = shipView.renderCompactShipDetails();
            String[] detailLines = shipDetails.split("\n");
            
            for (String line : detailLines) {
                if (line.length() > width) {
                    line = line.substring(0, width - 3) + "...";
                }
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                if (currentY > startY + 30) break;
            }
        }

    }
    
    /**
     * Renders the central content, including the selected player, readiness status, and instructions.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param startY the starting Y coordinate
     * @param width  the maximum width for rendering
     */
    private void renderCentralContent(TUIScreenBuffer buffer, int startX, int startY, int width) {
        int currentY = startY;
        
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;
        
        String selectedPlayer = gameSnapshot.getMinAstronautPlayer();
        String zoneType = gameSnapshot.getZoneType();
        
        buffer.writeString(startX, currentY++, "🚀 COMBAT ZONE CARD ACTIVATED", TUIRenderer.COLOR_BRIGHT_CYAN);
        
        buffer.writeString(startX, currentY++, "🧑‍🚀 SELECTED PLAYER (minimum astronauts):", TUIRenderer.COLOR_BRIGHT_GREEN);
        buffer.writeString(startX + 2, currentY++, (selectedPlayer != null ? selectedPlayer : "N/A"), TUIRenderer.COLOR_BRIGHT_WHITE);
        currentY++;
        
        buffer.writeString(startX, currentY++, "This player was automatically selected because", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX, currentY++, "they have the fewest number of astronauts.", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX, currentY++, "The game will continue with zone-specific actions.", TUIRenderer.COLOR_WHITE);
        currentY++;
        
    
        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        List<String> playerNames = gameSnapshot.getPlayerNames();
        
        if (playerNames != null) {
            buffer.writeString(startX, currentY++, "📊 PLAYER READINESS STATUS:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            currentY++;
            
            for (String playerName : playerNames) {
                boolean isReady = readyPlayers != null && readyPlayers.contains(playerName);
                String status = isReady ? "✅ READY" : "⏳ WAITING";
                String color = isReady ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;
                buffer.writeString(startX + 2, currentY++, playerName + ": " + status, color);
            }
            
            currentY++;
            int totalPlayers = playerNames.size();
            int readyCount = readyPlayers != null ? readyPlayers.size() : 0;
            buffer.writeString(startX, currentY++, String.format("Ready players: %d/%d", readyCount, totalPlayers), 
                             TUIRenderer.COLOR_BRIGHT_CYAN);
        }
    }
    
    /**
     * Renders the combat zone card in the right column.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the starting X coordinate
     * @param startY   the starting Y coordinate
     * @param maxWidth the maximum width for rendering
     * @param maxHeight the maximum height available for rendering
     */
    private void renderCard(TUIScreenBuffer buffer, int startX, int startY, int maxWidth, int maxHeight) {
        if (gameSnapshot.getCombatZoneCard() != null) {
            buffer.writeString(startX, startY, "🎴 COMBAT ZONE CARD:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardDisplay = cardView.renderCardData(gameSnapshot.getCombatZoneCard());
            String[] cardLines = cardDisplay.split("\n");
            
            int currentY = startY + 2;
            
        
            for (int i = 0; i < cardLines.length && (currentY - startY) < maxHeight; i++) {
                String line = cardLines[i];
                
            
                if (line.length() <= maxWidth) {
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                } else {
                
                    buffer.writeString(startX, currentY++, line.substring(0, maxWidth - 3) + "...", TUIRenderer.COLOR_WHITE);
                }
            }

        } else {
            buffer.writeString(startX, startY, "❌ No Combat Zone card available", TUIRenderer.COLOR_RED);
        }
    }

    /**
     * Returns a string describing the available commands for this state.
     *
     * @return a string listing available commands
     */
    @Override
    public String renderAvailableCommands() {
        return """
                ready - Confirm you have acknowledged the selection and proceed to the next phase
                quit  - Exit the game
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🧑‍🚀 COMBAT ZONE - MINIMUM ASTRONAUT SELECTION 🧑‍🚀";
    }
}
