package org.example.View.TUI.StateViews.CombatZone;

import java.util.List;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class MinAstronautStateTUIView implements StateTUIView {
    
    private GameStateSnapshot gameSnapshot;
    
    public MinAstronautStateTUIView() {
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY, "Error: game snapshot not available", TUIRenderer.COLOR_RED);
            return;
        }

        // Layout migliorato: Ship (left) | Central Text | Card (right)
        int leftColumnStart = 2;
        int leftColumnWidth = 35;
        int centerColumnStart = leftColumnStart + leftColumnWidth + 4;
        int centerColumnWidth = 50;
        int rightColumnStart = centerColumnStart + centerColumnWidth + 20;
        int rightColumnWidth = 45; // Aumentato lo spazio per la carta
        
        int currentY = startY + 1;
        
        // Render ship on the left
        renderShip(buffer, player, leftColumnStart, currentY, leftColumnWidth);
        
        // Render central content
        renderCentralContent(buffer, centerColumnStart, currentY, centerColumnWidth);
        
        // Render card on the right with improved formatting
        renderCard(buffer, rightColumnStart, currentY, rightColumnWidth, maxHeight - currentY - 5);
    }
    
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
            
            // Ship details
            currentY += 2;
            buffer.writeString(startX, currentY++, "📊 SHIP DETAILS:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            String shipDetails = shipView.renderCompactShipDetails();
            String[] detailLines = shipDetails.split("\n");
            
            for (String line : detailLines) {
                if (line.length() > width) {
                    line = line.substring(0, width - 3) + "...";
                }
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                if (currentY > startY + 30) break; // Limit display
            }
        }
    }
    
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
        
        // Ready players status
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
    
    private void renderCard(TUIScreenBuffer buffer, int startX, int startY, int maxWidth, int maxHeight) {
        if (gameSnapshot.getCombatZoneCard() != null) {
            buffer.writeString(startX, startY, "🎴 COMBAT ZONE CARD:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardDisplay = cardView.renderCardData(gameSnapshot.getCombatZoneCard());
            String[] cardLines = cardDisplay.split("\n");
            
            int currentY = startY + 2;
            
            // Visualizza la carta con formattazione migliorata
            for (int i = 0; i < cardLines.length && (currentY - startY) < maxHeight; i++) {
                String line = cardLines[i];
                
                // Non tagliare le linee se sono più corte della larghezza massima
                if (line.length() <= maxWidth) {
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                } else {
                    // Solo se necessario, taglia le linee molto lunghe
                    buffer.writeString(startX, currentY++, line.substring(0, maxWidth - 3) + "...", TUIRenderer.COLOR_WHITE);
                }
            }

        } else {
            buffer.writeString(startX, startY, "❌ No Combat Zone card available", TUIRenderer.COLOR_RED);
        }
    }

    @Override
    public String renderAvailableCommands() {
        return """
                ready - Confirm you have acknowledged the selection and proceed to the next phase
                quit  - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🧑‍🚀 COMBAT ZONE - MINIMUM ASTRONAUT SELECTION 🧑‍🚀";
    }
}
