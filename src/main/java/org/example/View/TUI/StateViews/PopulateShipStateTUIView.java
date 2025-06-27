package org.example.View.TUI.StateViews;

import java.util.List;
import java.util.Map;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Player;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class PopulateShipStateTUIView implements StateTUIView{
    private PopulateShipStateSnapshot populateSnapshot;
    private GameStateSnapshot gameSnapshot;

    public PopulateShipStateTUIView() {
        // Costruttore senza parametri
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
        if (gameSnapshot != null && gameSnapshot.getPopulateShipStateSnapshot() != null) {
            this.populateSnapshot = gameSnapshot.getPopulateShipStateSnapshot();
        }
    }

    public String renderInstructions() {
        return "Populate Ship State!";
    }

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

        // Colonna sinistra
        int leftCol = startX;
        int y = currentY;
        // Titolo
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;
        
        // Nave del player con cambiamenti in tempo reale
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You) - LIVE PREVIEW", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        
        // === SEZIONE CAMBIAMENTI SHIP (NUOVA) ===
        renderShipChangesSection(buffer, leftCol, y, maxY, player);
        y += calculateShipChangesSectionHeight();

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        ry++;
        
        // Available commands
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // State information
        buffer.writeString(rightCol, ry++, "🚀 Ship Population Phase", TUIRenderer.COLOR_BRIGHT_YELLOW);
        ry++;
        
        // === DETTAGLI SHIP AGGIORNATI IN TEMPO REALE ===
        renderLiveShipDetails(buffer, rightCol, ry, maxY, player);
    }

    /**
     * Renderizza una sezione dedicata ai cambiamenti della ship
     */
    private void renderShipChangesSection(TUIScreenBuffer buffer, int x, int y, int maxY, Player player) {
        buffer.writeString(x, y++, "🔄 === SHIP CHANGES STATUS ===", TUIRenderer.COLOR_BRIGHT_CYAN);
        y++;
        
        // Stato generale dei cambiamenti
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? 
                gameSnapshot.getCurrentPlayer().getNickname() : player.getNickname();
            List<org.example.Network.DTO.Component.CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(currentPlayerNick);
            
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                buffer.writeString(x, y++, String.format("⚠️  %d Pending Changes:", playerPendingChanges.size()), 
                    TUIRenderer.COLOR_YELLOW);
                
                for (org.example.Network.DTO.Component.CabineData cabinData : playerPendingChanges) {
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
        
        // Cambiamenti recenti (cronologia)
        if (populateSnapshot != null && populateSnapshot.getRecentCabinChanges() != null && 
            !populateSnapshot.getRecentCabinChanges().isEmpty()) {
            
            buffer.writeString(x, y++, "📜 Recent Changes History:", TUIRenderer.COLOR_PURPLE);
            List<String> changes = populateSnapshot.getRecentCabinChanges();
            
            // Mostra gli ultimi 5 cambiamenti SENZA troncarli
            int startIdx = Math.max(0, changes.size() - 5);
            for (int i = startIdx; i < changes.size() && y < maxY - 2; i++) {
                String change = changes.get(i);
                // Rimuovo il troncamento artificiale - mostra il messaggio completo
                buffer.writeString(x + 2, y++, "• " + change, TUIRenderer.COLOR_WHITE);
            }
        }
    }

    /**
     * Renderizza i dettagli della ship aggiornati in tempo reale
     */
    private void renderLiveShipDetails(TUIScreenBuffer buffer, int x, int y, int maxY, Player player) {
        buffer.writeString(x, y++, "📊 === LIVE SHIP DETAILS ===", TUIRenderer.COLOR_BRIGHT_CYAN);
        y++;
        
        // Prepara i cambiamenti pendenti per questo player
        java.util.Map<java.awt.Point, org.example.Network.DTO.Component.CabineData> pendingChanges = null;
        String currentPlayerNick = player.getNickname();
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            List<org.example.Network.DTO.Component.CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(currentPlayerNick);
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                pendingChanges = new java.util.HashMap<>();
                for (org.example.Network.DTO.Component.CabineData cabinData : playerPendingChanges) {
                    pendingChanges.put(new java.awt.Point(cabinData.getX(), cabinData.getY()), cabinData);
                }
            }
        }
        
        // Mostra i dettagli con i cambiamenti applicati SOLO se ci sono pending, altrimenti mostra i dati reali
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] details;
        if (pendingChanges != null && !pendingChanges.isEmpty()) {
            details = playerShipView.renderCompactShipDetails(pendingChanges).split("\\r?\\n");
        } else {
            details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        }
        
        for (String line : details) {
            if (y >= maxY - 2) break;
            
            // Evidenzia le linee che contengono [PENDING]
            if (line.contains("[PENDING]")) {
                buffer.writeString(x, y++, line.replace("[PENDING]", "[🔄 PENDING]"), TUIRenderer.COLOR_BRIGHT_YELLOW);
            } else {
                buffer.writeString(x, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
            }
        }
        
        // Statistiche sui cambiamenti
        if (pendingChanges != null && !pendingChanges.isEmpty()) {
            y++;
            buffer.writeString(x, y++, "🔢 Change Summary:", TUIRenderer.COLOR_BRIGHT_CYAN);
            
            int brownAliens = 0, purpleAliens = 0, totalAstronauts = 0;
            for (org.example.Network.DTO.Component.CabineData cabinData : pendingChanges.values()) {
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
     * Calcola l'altezza necessaria per la sezione dei cambiamenti
     */
    private int calculateShipChangesSectionHeight() {
        int height = 8; // Base aumentata: titolo + debug info + spazio
        
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? 
                gameSnapshot.getCurrentPlayer().getNickname() : "unknown";
            List<org.example.Network.DTO.Component.CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(currentPlayerNick);
            
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                height += playerPendingChanges.size() + 2; // +2 per header e spazio
            }
            
            if (populateSnapshot.getRecentCabinChanges() != null && !populateSnapshot.getRecentCabinChanges().isEmpty()) {
                height += Math.min(5, populateSnapshot.getRecentCabinChanges().size()) + 2; // Aumentato da 3 a 5 + header
            }
        }
        
        return Math.min(height, 25); // Aumentato il limite massimo da 15 a 25
    }

    public String renderAvailableCommands() {
        return """
                quit                        - Exit the game
                choose cabin <row> <col>   - Change from Astronaut to an alien
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏠 SHIP POPULATION - Configure Your Cabins! 🚀";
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
}
