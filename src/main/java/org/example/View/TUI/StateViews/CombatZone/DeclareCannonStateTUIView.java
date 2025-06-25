package org.example.View.TUI.StateViews.CombatZone;

import java.util.HashMap;
import java.util.Map;

import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class DeclareCannonStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonStateTUIView() {
        this.gameSnapshot = null;
    }

    // Metodo per aggiornare lo snapshot generale (per compatibilità)
    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY + 1, "Waiting for game data...", TUIRenderer.COLOR_WHITE);
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;

        // Colonna sinistra
        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;

        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        // Navi nemiche dal GameStateSnapshot
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getOtherPlayersShips() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getOtherPlayersShips().entrySet()) {
                if (y >= maxY) break;
                String enemyNickname = entry.getKey();
                PlayerShipData enemyShipData = entry.getValue();
                buffer.writeString(leftCol, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                String[] enemyShipArt = renderCompactEnemyShipFromData(enemyShipData).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                }
                y++;
            }
        }

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // --- STAMPA CARTA COMBAT ZONE ---
        AdventureCardData combatZoneCard = null;
        if (gameSnapshot != null && gameSnapshot.getCombatZoneCard() != null) {
            combatZoneCard = gameSnapshot.getCombatZoneCard();
        }
        int cardCol = leftCol + 50; // posizione a destra della nave
        int cardY = startY + 1;
        if (combatZoneCard != null) {
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardArt = cardView.renderCardData(combatZoneCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (String line : cardLines) {
                if (cardY >= maxY) break;
                buffer.writeString(cardCol, cardY++, line, TUIRenderer.COLOR_BRIGHT_RED);
            }
        }

        // Dopo la carta, stampa aggiornamenti di stato e comandi disponibili
        int infoCol = leftCol + 90;
        int infoY = startY + 1;

        // Calcola myIndex
        int myIndex = -1;
        if (gameSnapshot != null && gameSnapshot.getRanking() != null) {
            for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                if (gameSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    myIndex = i;
                    break;
                }
            }
        }

        // --- TURNO E STATO ---
        String currentPlayerNick = gameSnapshot != null && gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey().getNickname() : null;

        if (currentPlayerNick != null) {
            buffer.writeString(infoCol, infoY++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            infoY++;
        }

        // Mostra dettagli SOLO se è il tuo turno
        if (gameSnapshot != null && myIndex == gameSnapshot.getCurrentPlayerIndex()) {
            buffer.writeString(infoCol, infoY++, "It's your turn to declare cannon power in the Combat Zone!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else {
            buffer.writeString(infoCol, infoY++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to declare cannon power...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // State information
        if (gameSnapshot != null && gameSnapshot.getCombatZoneCard() != null) {
            // Status message
            String statusMsg = getStatusMessage(gameSnapshot, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(infoCol, infoY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                infoY++;
            }

            // Cannon power details
            infoY = renderCannonPowerDetails(buffer, infoCol, infoY, maxY, gameSnapshot, player);
        } else if (gameSnapshot != null) {
            // Verify we're in the correct state
            if (!"DeclareCannonState".equals(gameSnapshot.getStateName())) {
                buffer.writeString(infoCol, infoY++, "⚠️ Wrong state: " + gameSnapshot.getStateName(), TUIRenderer.COLOR_RED);
                infoY++;
                return;
            }

            // Show basic info from snapshot
            buffer.writeString(infoCol, infoY++, "🎯 Combat Zone Active", TUIRenderer.COLOR_BRIGHT_YELLOW);
            infoY++;

            if (gameSnapshot.getLastActionPlayer() != null) {
                buffer.writeString(infoCol, infoY++, "Last action: " + gameSnapshot.getLastActionPlayer(), TUIRenderer.COLOR_BRIGHT_CYAN);
                infoY++;
            }

            // Mostra dettagli zona e giocatori pronti
            buffer.writeString(infoCol, infoY++, String.format("Current Zone: %d", gameSnapshot.getCurrentZone()), TUIRenderer.COLOR_BRIGHT_CYAN);
            if (gameSnapshot.getReadyPlayers() != null && !gameSnapshot.getReadyPlayers().isEmpty()) {
                buffer.writeString(infoCol, infoY++, "Ready Players:", TUIRenderer.COLOR_BRIGHT_GREEN);
                for (String nick : gameSnapshot.getReadyPlayers()) {
                    buffer.writeString(infoCol + 2, infoY++, nick, TUIRenderer.COLOR_GREEN);
                }
            }
            if (gameSnapshot.getPlayerCannonPowers() != null && !gameSnapshot.getPlayerCannonPowers().isEmpty()) {
                buffer.writeString(infoCol, infoY++, "Cannon Power per Player:", TUIRenderer.COLOR_BRIGHT_YELLOW);
                for (java.util.Map.Entry<String, Double> entry : gameSnapshot.getPlayerCannonPowers().entrySet()) {
                    buffer.writeString(infoCol + 2, infoY++, entry.getKey() + ": " + entry.getValue(), TUIRenderer.COLOR_YELLOW);
                }
            }
            infoY++;
        }

        infoY++;
        buffer.writeString(infoCol, infoY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(infoCol + 2, infoY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        infoY++;
    }

    // Metodi helper per accedere ai dati dal GameStateSnapshot
    private boolean isPlayerReadyHelper(String playerNickname) {
        if (gameSnapshot == null || gameSnapshot.getReadyPlayers() == null) {
            return false;
        }
        return gameSnapshot.getReadyPlayers().contains(playerNickname);
    }

    private double getPlayerPowerHelper(String playerNickname) {
        if (gameSnapshot == null || gameSnapshot.getPlayerCannonPowers() == null) {
            return 0.0;
        }
        return gameSnapshot.getPlayerCannonPowers().getOrDefault(playerNickname, 0.0);
    }

    private Map<String, Integer> getPlayerBatteriesHelper(String playerNickname) {
        if (gameSnapshot == null || gameSnapshot.getPlayerSelectedCannonBatteries() == null) {
            return new HashMap<>();
        }
        return gameSnapshot.getPlayerSelectedCannonBatteries().getOrDefault(playerNickname, new HashMap<>());
    }

    private int getTotalPlayersReady() {
        if (gameSnapshot == null || gameSnapshot.getReadyPlayers() == null) {
            return 0;
        }
        return gameSnapshot.getReadyPlayers().size();
    }

    private int getTotalPlayers() {
        if (gameSnapshot == null || gameSnapshot.getOtherPlayersShips() == null) {
            return 1; // Solo il player corrente
        }
        return gameSnapshot.getOtherPlayersShips().size() + 1; // Altri giocatori + player corrente
    }

    private String getStatusMessage(GameStateSnapshot gameSnapshot, Player player) {
        StringBuilder status = new StringBuilder();
        
        if (isPlayerReadyHelper(player.getNickname())) {
            status.append("✅ Ready");
        } else {
            status.append("⏳ Waiting");
        }
        
        status.append(String.format(" (%d/%d players ready)", 
            getTotalPlayersReady(), getTotalPlayers()));
        
        return status.toString();
    }

    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int infoCol, int infoY, int maxY, 
                                       GameStateSnapshot gameSnapshot, Player player) {
        
        buffer.writeString(infoCol, infoY++, "🔫 Cannon Power Status:", TUIRenderer.COLOR_BRIGHT_YELLOW);
        
        // Player's cannon power
        double playerPower = getPlayerPowerHelper(player.getNickname());
        String readyStatus = isPlayerReadyHelper(player.getNickname()) ? "✅" : "⏳";
        buffer.writeString(infoCol + 2, infoY++, 
            String.format("%s %s: %.1f", readyStatus, player.getNickname(), playerPower), 
            TUIRenderer.COLOR_BRIGHT_GREEN);
        
        // Other players' powers (se disponibili)
        if (gameSnapshot.getPlayerCannonPowers() != null) {
            for (Map.Entry<String, Double> entry : gameSnapshot.getPlayerCannonPowers().entrySet()) {
                if (!entry.getKey().equals(player.getNickname())) {
                    String otherReadyStatus = isPlayerReadyHelper(entry.getKey()) ? "✅" : "⏳";
                    buffer.writeString(infoCol + 2, infoY++, 
                        String.format("%s %s: %.1f", otherReadyStatus, entry.getKey(), entry.getValue()), 
                        TUIRenderer.COLOR_YELLOW);
                }
            }
        }
        
        infoY++;
        
        // Player's selected batteries
        Map<String, Integer> playerBatteries = getPlayerBatteriesHelper(player.getNickname());
        if (!playerBatteries.isEmpty()) {
            buffer.writeString(infoCol, infoY++, "🔋 Your Selected Batteries:", TUIRenderer.COLOR_BRIGHT_CYAN);
            for (Map.Entry<String, Integer> battery : playerBatteries.entrySet()) {
                buffer.writeString(infoCol + 2, infoY++, 
                    String.format("%s: %d", battery.getKey(), battery.getValue()), 
                    TUIRenderer.COLOR_CYAN);
            }
            infoY++;
        }
        
        return infoY;
    }

    private String renderCompactEnemyShipFromData(PlayerShipData shipData) {
        StringBuilder sb = new StringBuilder();
        
        if (shipData.getShipGrid() != null) {
            int componentCount = 0;
            for (int i = 0; i < shipData.getShipGrid().length; i++) {
                for (int j = 0; j < shipData.getShipGrid()[i].length; j++) {
                    if (shipData.getShipGrid()[i][j] != null) {
                        componentCount++;
                    }
                }
            }
            sb.append("Ship Components: ").append(componentCount).append("\n");
        }
        
        sb.append("Astronauts: ").append(shipData.getNumAstronaut()).append("\n");
        sb.append("Credits: ").append(shipData.getCredit()).append("\n");
        
        return sb.toString();
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                add battery <row> <col> - Select/deselect battery for cannon
                declare double cannon <row> <col> - Select/deselect double cannon
                ready - Lock in your cannon configuration
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 DECLARE CANNON - Choose your weapons for combat! 🔫";
    }
}

