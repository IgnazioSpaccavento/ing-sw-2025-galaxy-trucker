package org.example.View.TUI.StateViews;

import java.util.List;

import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Player;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for displaying the ship population state, allowing players to configure their ship's cabins
 * with astronauts and aliens. Shows live preview, pending changes, recent changes, and available commands.
 */
public class PopulateShipStateTUIView implements StateTUIView{
    /**
     * Snapshot of the populate ship state, containing pending and recent cabin changes.
     */
    private PopulateShipStateSnapshot populateSnapshot;
    /**
     * Snapshot of the overall game state during the ship population phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a PopulateShipStateTUIView with no initial game snapshot.
     */
    public PopulateShipStateTUIView() {
        
    }

    /**
     * Sets the game state snapshot to be used for rendering the ship population view.
     *
     * @param gameSnapshot the snapshot of the game state during the ship population phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
        if (gameSnapshot != null && gameSnapshot.getPopulateShipStateSnapshot() != null) {
            this.populateSnapshot = gameSnapshot.getPopulateShipStateSnapshot();
        }
    }

    /**
     * Returns instructions for the ship population state.
     *
     * @return the instructions as a string
     */
    public String renderInstructions() {
        return "Populate Ship State!";
    }

    /**
     * Renders the ship population state view, including live preview, pending changes, recent changes,
     * and available commands.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per PopulateShipStateTUIView");
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        
        int leftCol = startX;
        int y = currentY;
        
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;
        
        
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You) - LIVE PREVIEW", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        
        
        renderShipChangesSection(buffer, leftCol, y, maxY, player);
        y += calculateShipChangesSectionHeight();

        
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        ry++;
        
        
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        
        buffer.writeString(rightCol, ry++, "🚀 Ship Population Phase", TUIRenderer.COLOR_BRIGHT_YELLOW);
        ry++;
        
        
        renderLiveShipDetails(buffer, rightCol, ry, maxY, player);
    }

    /**
     * Renders the section showing pending and recent ship changes for the player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param x        the X coordinate to start rendering
     * @param y        the Y coordinate to start rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player whose changes are being shown
     */
    private void renderShipChangesSection(TUIScreenBuffer buffer, int x, int y, int maxY, Player player) {
        buffer.writeString(x, y++, "🔄 === SHIP CHANGES STATUS ===", TUIRenderer.COLOR_BRIGHT_CYAN);
        y++;
        
        
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? 
                gameSnapshot.getCurrentPlayer().getNickname() : player.getNickname();
            List<CabineData> playerPendingChanges =
                populateSnapshot.getPendingCabinChanges().get(currentPlayerNick);
            
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                buffer.writeString(x, y++, String.format("⚠️  %d Pending Changes:", playerPendingChanges.size()), 
                    TUIRenderer.COLOR_YELLOW);
                
                for (CabineData cabinData : playerPendingChanges) {
                    if (y >= maxY - 2) break;
                    
                    String changeType = "";
                    String changeColor = TUIRenderer.COLOR_WHITE;
                    
                    if (cabinData.isHasBrownAlien()) {
                        changeType = "🟤 Brown Alien Added";
                        changeColor = TUIRenderer.COLOR_BRIGHT_YELLOW;
                    } else if (cabinData.isHasPurpleAlien()) {
                        changeType = "🟣 Purple Alien Added";
                        changeColor = TUIRenderer.COLOR_BRIGHT_PURPLE;
                    } else {
                        changeType = String.format("👨‍🚀 %d Astronauts", cabinData.getNumAstronauts());
                        changeColor = TUIRenderer.COLOR_BRIGHT_BLUE;
                    }
                    
                    String changeInfo = String.format("  • Cabin (%d,%d): %s", 
                        cabinData.getX(), cabinData.getY(), changeType);
                    
                    buffer.writeString(x, y++, changeInfo, changeColor);
                }
                y++;
            } else {
                buffer.writeString(x, y++, "✅ No Pending Changes", TUIRenderer.COLOR_BRIGHT_GREEN);
                y++;
            }
        }
        
        
        if (populateSnapshot != null && populateSnapshot.getRecentCabinChanges() != null && 
            !populateSnapshot.getRecentCabinChanges().isEmpty()) {
            
            buffer.writeString(x, y++, "📜 Recent Changes History:", TUIRenderer.COLOR_PURPLE);
            List<String> changes = populateSnapshot.getRecentCabinChanges();
            
            
            int startIdx = Math.max(0, changes.size() - 5);
            for (int i = startIdx; i < changes.size() && y < maxY - 2; i++) {
                String change = changes.get(i);
                
                buffer.writeString(x + 2, y++, "• " + change, TUIRenderer.COLOR_WHITE);
            }
        }
    }

    /**
     * Renders the live ship details, including pending changes, for the player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param x        the X coordinate to start rendering
     * @param y        the Y coordinate to start rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player whose ship details are being shown
     */
    private void renderLiveShipDetails(TUIScreenBuffer buffer, int x, int y, int maxY, Player player) {
        buffer.writeString(x, y++, "📊 === LIVE SHIP DETAILS ===", TUIRenderer.COLOR_BRIGHT_CYAN);
        y++;
        
        
        java.util.Map<java.awt.Point, CabineData> pendingChanges = null;
        String currentPlayerNick = player.getNickname();
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            List<CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(currentPlayerNick);
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                pendingChanges = new java.util.HashMap<>();
                for (CabineData cabinData : playerPendingChanges) {
                    pendingChanges.put(new java.awt.Point(cabinData.getX(), cabinData.getY()), cabinData);
                }
            }
        }
        
        
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] details;
        if (pendingChanges != null && !pendingChanges.isEmpty()) {
            details = playerShipView.renderCompactShipDetails(pendingChanges).split("\\r?\\n");
        } else {
            details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        }
        
        for (String line : details) {
            if (y >= maxY - 2) break;
            
            
            if (line.contains("[PENDING]")) {
                buffer.writeString(x, y++, line.replace("[PENDING]", "[🔄 PENDING]"), TUIRenderer.COLOR_BRIGHT_YELLOW);
            } else {
                buffer.writeString(x, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
            }
        }
        
        
        if (pendingChanges != null && !pendingChanges.isEmpty()) {
            y++;
            buffer.writeString(x, y++, "🔢 Change Summary:", TUIRenderer.COLOR_BRIGHT_CYAN);
            
            int brownAliens = 0, purpleAliens = 0, totalAstronauts = 0;
            for (CabineData cabinData : pendingChanges.values()) {
                if (cabinData.isHasBrownAlien()) brownAliens++;
                if (cabinData.isHasPurpleAlien()) purpleAliens++;
                totalAstronauts += cabinData.getNumAstronauts();
            }
            
            if (brownAliens > 0) {
                buffer.writeString(x + 2, y++, String.format("🟤 Brown Aliens: +%d", brownAliens), 
                    TUIRenderer.COLOR_BRIGHT_YELLOW);
            }
            if (purpleAliens > 0) {
                buffer.writeString(x + 2, y++, String.format("🟣 Purple Aliens: +%d", purpleAliens), 
                    TUIRenderer.COLOR_BRIGHT_PURPLE);
            }
            if (totalAstronauts > 0) {
                buffer.writeString(x + 2, y++, String.format("👨‍🚀 Total Astronauts: %d", totalAstronauts), 
                    TUIRenderer.COLOR_BRIGHT_BLUE);
            }
        }
    }

    /**
     * Calculates the height of the ship changes section for layout purposes.
     *
     * @return the estimated height of the ship changes section
     */
    private int calculateShipChangesSectionHeight() {
        int height = 8; 
        
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? 
                gameSnapshot.getCurrentPlayer().getNickname() : "unknown";
            List<CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(currentPlayerNick);
            
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                height += playerPendingChanges.size() + 2; 
            }
            
            if (populateSnapshot.getRecentCabinChanges() != null && !populateSnapshot.getRecentCabinChanges().isEmpty()) {
                height += Math.min(5, populateSnapshot.getRecentCabinChanges().size()) + 2; 
            }
        }
        
        return Math.min(height, 25); 
    }

    /**
     * Returns a string listing the available commands in the ship population state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                quit                        - Exit the game
                choose cabin <row> <col>    - Change from Astronaut to an alien
                ready                       - Mark yourself as ready to go
                """;
    }

    /**
     * Returns the title of the ship population state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🏠 SHIP POPULATION - Configure Your Cabins! 🚀";
    }

    /**
     * Calculates the visual width of a string, accounting for wide characters (e.g., emojis).
     *
     * @param text the string to measure
     * @return the visual width of the string
     */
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

    /**
     * Determines if a Unicode code point is a wide character (e.g., emoji).
     *
     * @param codePoint the Unicode code point
     * @return true if the character is wide, false otherwise
     */
    private boolean isWideCharacter(int codePoint) {
        return (codePoint >= 0x1F300 && codePoint <= 0x1F9FF) ||
                (codePoint >= 0x1F600 && codePoint <= 0x1F64F) ||
                (codePoint >= 0x2600 && codePoint <= 0x26FF) ||
                (codePoint >= 0x2700 && codePoint <= 0x27BF) ||
                (codePoint >= 0xFE00 && codePoint <= 0xFE0F) ||
                (codePoint >= 0x1F1E6 && codePoint <= 0x1F1FF);
    }
}
