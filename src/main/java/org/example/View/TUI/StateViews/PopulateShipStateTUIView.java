package org.example.View.TUI.StateViews;

import java.util.List;
import java.util.Map;

import org.example.Network.DTO.Component.CabineData;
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
        this.gameSnapshot = null;
        this.populateSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
        if (gameSnapshot != null && gameSnapshot.getPopulateShipStateSnapshot() != null) {
            this.populateSnapshot = gameSnapshot.getPopulateShipStateSnapshot();
        }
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

        int y = currentY;
        buffer.writeString(startX, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;
        buffer.writeString(startX, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        buffer.writeString(startX, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();
                
                if (nickname.equals(player.getNickname())) {
                    continue;
                }
                
                if (y >= maxY) break;
                buffer.writeString(startX, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, startX, y, maxY, nickname, playerData);
                y += 4;
            }
        }
        buffer.writeString(startX, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        
        Map<java.awt.Point, CabineData> pendingChanges = null;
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
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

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
        
        if (populateSnapshot != null && populateSnapshot.getPendingCabinChanges() != null) {
            List<org.example.Network.DTO.Component.CabineData> playerPendingChanges = 
                populateSnapshot.getPendingCabinChanges().get(player.getNickname());
            if (playerPendingChanges != null && !playerPendingChanges.isEmpty()) {
                buffer.writeString(rightCol, ry++, "⚠️  Pending Changes:", TUIRenderer.COLOR_YELLOW);
                for (org.example.Network.DTO.Component.CabineData cabinData : playerPendingChanges) {
                    if (ry >= maxY - 2) break;
                    String changeInfo = String.format("  • Cabin (%d,%d): ", 
                        cabinData.getX(), cabinData.getY());
                    
                    if (cabinData.isHasBrownAlien()) {
                        changeInfo += "🟤 Brown Alien";
                    } else if (cabinData.isHasPurpleAlien()) {
                        changeInfo += "🟣 Purple Alien";
                    } else {
                        changeInfo += String.format("%d astronauts", cabinData.getNumAstronauts());
                    }
                    
                    buffer.writeString(rightCol + 2, ry++, changeInfo, TUIRenderer.COLOR_WHITE);
                }
                ry++;
            }
        }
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

}
