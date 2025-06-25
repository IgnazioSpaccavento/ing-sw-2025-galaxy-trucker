package org.example.View.TUI.StateViews;

import java.util.List;
import java.util.Map;

import org.example.AdventureCard.StarDust;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.StardustTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class StarDustStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private StarDust card;

    public StarDustStateTUIView() {
        // Costruttore senza parametri
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per StarDustStateTUIView");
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

        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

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

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot.getStarDustCard() != null) {
            this.card = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }

        ry += 5;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        ry = renderStarDustStatusMessage(buffer, rightCol, ry, maxY, player);
        ry = renderReadyPlayersInfo(buffer, rightCol, ry, maxY);
        ry = renderRecentActions(buffer, rightCol, ry, maxY);

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;
        
        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    private StarDust renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getStarDustCard();
        StarDust tempCard = null;

        if (cardData != null && "StarDust".equals(cardData.getCardType())) {
            tempCard = new StarDust(
                    cardData.getId(),
                    cardData.getLevel()
            );

            StardustTUIView cardView = new StardustTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
    }

    private int renderStarDustStatusMessage(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX, currentY++, "✨ STAR DUST ENCOUNTER ✨", TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        boolean isPlayerReady = readyPlayers != null && readyPlayers.contains(player.getNickname());

        if (isPlayerReady) {
            buffer.writeString(startX, currentY++, "✅ You are ready!", TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 2, currentY++, "Waiting for other players...", TUIRenderer.COLOR_WHITE);
        } else {
            buffer.writeString(startX, currentY++, "⏰ YOUR TURN: Get ready to continue!", TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 2, currentY++, "Use 'ready' command when prepared", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        return currentY + 1;
    }

    private int renderReadyPlayersInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 10) return currentY;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        int totalPlayers = gameSnapshot.getRanking() != null ? gameSnapshot.getRanking().size() : 0;

        buffer.writeString(startX, currentY++, "👥 Player Readiness:", TUIRenderer.COLOR_BRIGHT_CYAN);

        if (readyPlayers != null && totalPlayers > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Ready: %d/%d players", readyPlayers.size(), totalPlayers), TUIRenderer.COLOR_WHITE);
            currentY++;

            buffer.writeString(startX + 2, currentY++, "Ready Players:", TUIRenderer.COLOR_CYAN);
            if (readyPlayers.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "• None yet", TUIRenderer.COLOR_BRIGHT_BLACK);
            } else {
                for (String playerName : readyPlayers) {
                    buffer.writeString(startX + 4, currentY++, String.format("• %s ✓", playerName), TUIRenderer.COLOR_GREEN);
                }
            }
            currentY++;

            buffer.writeString(startX + 2, currentY++, "Waiting for:", TUIRenderer.COLOR_CYAN);
            if (gameSnapshot.getRanking() != null) {
                boolean anyWaiting = false;
                for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                    String playerName = gameSnapshot.getRanking().get(i).getKey().getNickname();
                    if (!readyPlayers.contains(playerName)) {
                        buffer.writeString(startX + 4, currentY++, String.format("• %s ⏳", playerName), TUIRenderer.COLOR_YELLOW);
                        anyWaiting = true;
                    }
                }
                if (!anyWaiting) {
                    buffer.writeString(startX + 4, currentY++, "• All players ready!", TUIRenderer.COLOR_BRIGHT_GREEN);
                }
            }
        }

        return currentY + 1;
    }

    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4) return currentY;

        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText = "";
            switch (lastAction) {
                case "ready":
                    actionText = String.format("%s is ready to continue", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    public String renderAvailableCommands() {
        return """
                ready   - Finish
                quit    - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "✨ STAR DUST ✨";
    }

    /**
     * Converte il colore del giocatore nel codice colore TUI corrispondente
     */
    private String getPlayerTUIColor(String playerColor) {
        if (playerColor == null) return TUIRenderer.COLOR_WHITE;
        
        return switch (playerColor.toLowerCase()) {
            case "red", "r" -> TUIRenderer.COLOR_BRIGHT_RED;
            case "green", "g" -> TUIRenderer.COLOR_BRIGHT_GREEN;
            case "blue", "b" -> TUIRenderer.COLOR_BRIGHT_BLUE;
            case "yellow", "y" -> TUIRenderer.COLOR_BRIGHT_YELLOW;
            default -> TUIRenderer.COLOR_WHITE;
        };
    }
}