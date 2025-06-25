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
        // Nave del player
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        // Navi nemiche (compatto)
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();
                
                // Non mostrare la nave del giocatore corrente
                if (nickname.equals(player.getNickname())) {
                    continue;
                }
                
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, leftCol, y, maxY, nickname, playerData);
                y += 4; // Spazio per la nave nemica
            }
        }
        // Dettagli nave player
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        
        // Prepara i cambiamenti pendenti per questo player
        java.util.Map<java.awt.Point, org.example.Network.DTO.Component.CabineData> pendingChanges = null;
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            List<org.example.Network.DTO.Component.CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(player.getNickname());
            if (playerPendingChanges != null) {
                pendingChanges = new java.util.HashMap<>();
                for (org.example.Network.DTO.Component.CabineData cabinData : playerPendingChanges) {
                    pendingChanges.put(new java.awt.Point(cabinData.getX(), cabinData.getY()), cabinData);
                }
            }
        }
        
        String[] details = playerShipView.renderCompactShipDetails(pendingChanges).split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        // (Per PopulateShipState non c'è una carta specifica, ma puoi aggiungere qui se serve)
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
        
        // Mostra se ci sono cambiamenti pendenti
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            List<org.example.Network.DTO.Component.CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(player.getNickname());
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                buffer.writeString(rightCol, ry++, "⚠️  Pending Changes:", TUIRenderer.COLOR_YELLOW);
                for (org.example.Network.DTO.Component.CabineData cabinData : playerPendingChanges) {
                    if (ry >= maxY - 2) break;
                    String changeInfo = String.format("  • Cabin (%d,%d): ", 
                        cabinData.getX(), cabinData.getY());
                    
                    // Se ci sono alieni, mostra solo l'emoji dell'alieno
                    if (cabinData.isHasBrownAlien()) {
                        changeInfo += "🟤 Brown Alien";
                    } else if (cabinData.isHasPurpleAlien()) {
                        changeInfo += "🟣 Purple Alien";
                    } else {
                        // Altrimenti mostra il numero di astronauti
                        changeInfo += String.format("%d astronauts", cabinData.getNumAstronauts());
                    }
                    
                    buffer.writeString(rightCol + 2, ry++, changeInfo, TUIRenderer.COLOR_WHITE);
                }
                ry++;
            }
        }
        
        // Cambiamenti recenti delle cabine
        renderRecentCabinChanges(buffer, rightCol, ry, maxY);
    }

    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;
        
        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }
    
    private void renderRecentCabinChanges(TUIScreenBuffer buffer, int startX, int startY, int maxY) {
        
        if (populateSnapshot == null || populateSnapshot.getRecentCabinChanges() == null || populateSnapshot.getRecentCabinChanges().isEmpty()) {
            return;
        }
        
        int y = startY;
        buffer.writeString(startX, y++, "🔄 Recent Cabin Changes:", TUIRenderer.COLOR_PURPLE);
        y++;
        
        List<String> changes = populateSnapshot.getRecentCabinChanges();
        for (int i = changes.size() - 1; i >= 0 && y < maxY - 2; i--) {
            String change = changes.get(i);
            if (change.length() > 60) {
                change = change.substring(0, 57) + "...";
            }
            buffer.writeString(startX + 2, y++, "• " + change, TUIRenderer.COLOR_WHITE);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit                        - Exit the game
                choose cabine <row> <col>   - Change from Astronaut to an alien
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
