package org.example.View.TUI.StateViews;

import java.util.List;
import java.util.Map;

import org.example.AdventureCard.Epidemic;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.EpidemicTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class EpidemicStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private Epidemic card;

    public EpidemicStateTUIView() {
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY, "Game state not available", TUIRenderer.COLOR_RED);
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
                String enemyNickname = entry.getKey();
                if (!enemyNickname.equals(player.getNickname())) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                    String compactInfo = renderCompactEnemyShipFromData(entry.getValue());
                    String[] compactLines = compactInfo.split("\\r?\\n");
                    for (String line : compactLines) {
                        if (y >= maxY) break;
                        buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                    }
                    y++;
                }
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

        if (gameSnapshot != null && gameSnapshot.getEpidemicCard() != null) {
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

        if (gameSnapshot != null) {
            ry = renderEpidemicStatusMessage(buffer, rightCol, ry, maxY, player);
            ry = renderEpidemicEffectsInfo(buffer, rightCol, ry, maxY, player);
            ry = renderReadyPlayersInfo(buffer, rightCol, ry, maxY);
            ry = renderRecentActions(buffer, rightCol, ry, maxY);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        StringBuilder sb = new StringBuilder();
        sb.append("  Color: ").append(playerData.getPlayerColor()).append("\n");
        sb.append("  Credit: ").append(playerData.getCredit()).append("\n");
        sb.append("  Astronauts: ").append(playerData.getNumAstronaut()).append("\n");
        sb.append("  Connectors: ").append(playerData.getExposedConnectors());
        return sb.toString();
    }

    private Epidemic renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getEpidemicCard();
        Epidemic tempCard = null;

        if (cardData != null && "Epidemic".equals(cardData.getCardType())) {
            tempCard = new Epidemic(
                    cardData.getId(),
                    cardData.getLevel()
            );

            EpidemicTUIView cardView = new EpidemicTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_RED);
            }
        }

        return tempCard;
    }

    private int renderEpidemicStatusMessage(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX, currentY++, "☣️ EPIDEMIC OUTBREAK ☣️", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        boolean isPlayerReady = readyPlayers != null && readyPlayers.contains(player.getNickname());

        if (isPlayerReady) {
            buffer.writeString(startX, currentY++, "✅ You are ready!", TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 2, currentY++, "Waiting for other players...", TUIRenderer.COLOR_WHITE);
        } else {
            buffer.writeString(startX, currentY++, "⚠️ EPIDEMIC ACTIVE: Assess damage!", TUIRenderer.COLOR_BRIGHT_RED);
            buffer.writeString(startX + 2, currentY++, "Use 'ready' when finished reviewing", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        return currentY + 1;
    }

    private int renderEpidemicEffectsInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 12) return currentY;

        buffer.writeString(startX, currentY++, "🦠 Epidemic Effects:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        buffer.writeString(startX + 2, currentY++, "Infection Rules:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, "• Connected cabins with astronauts lose 1 crew", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Infection spreads through ship connections", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Each cabin can only be infected once", TUIRenderer.COLOR_WHITE);
        currentY++;

        buffer.writeString(startX + 2, currentY++, "💀 Impact Assessment:", TUIRenderer.COLOR_CYAN);
        int totalAstronauts = player.getShip().getNumAstronaut();
        String impactLevel = getImpactLevel(totalAstronauts);
        String impactColor = getImpactColor(totalAstronauts);

        buffer.writeString(startX + 4, currentY++, String.format("Remaining Astronauts: %d", totalAstronauts), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, String.format("Ship Status: %s", impactLevel), impactColor);

        if (totalAstronauts == 0) {
            buffer.writeString(startX + 4, currentY++, "⚠️ CRITICAL: No crew remaining!", TUIRenderer.COLOR_BRIGHT_RED);
        } else if (totalAstronauts <= 2) {
            buffer.writeString(startX + 4, currentY++, "⚠️ WARNING: Very low crew count!", TUIRenderer.COLOR_RED);
        }

        return currentY + 1;
    }

    private int renderReadyPlayersInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 8) return currentY;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        int totalPlayers = gameSnapshot.getRanking() != null ? gameSnapshot.getRanking().size() : 0;

        buffer.writeString(startX, currentY++, "👥 Player Status:", TUIRenderer.COLOR_BRIGHT_CYAN);

        if (readyPlayers != null && totalPlayers > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Ready: %d/%d players", readyPlayers.size(), totalPlayers), TUIRenderer.COLOR_WHITE);
            currentY++;

            if (readyPlayers.size() == totalPlayers) {
                buffer.writeString(startX + 2, currentY++, "✅ All players ready - continuing journey", TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                buffer.writeString(startX + 2, currentY++, "⏳ Waiting for players to assess damage:", TUIRenderer.COLOR_CYAN);
                if (gameSnapshot.getRanking() != null) {
                    for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                        String playerName = gameSnapshot.getRanking().get(i).getKey().getNickname();
                        if (!readyPlayers.contains(playerName)) {
                            buffer.writeString(startX + 4, currentY++, String.format("• %s", playerName), TUIRenderer.COLOR_YELLOW);
                        }
                    }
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
                    actionText = String.format("%s finished assessing epidemic damage", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    private String getImpactLevel(int astronauts) {
        if (astronauts == 0) return "ELIMINATED";
        if (astronauts <= 2) return "CRITICAL";
        if (astronauts <= 4) return "SEVERE";
        if (astronauts <= 6) return "MODERATE";
        return "MINIMAL";
    }

    private String getImpactColor(int astronauts) {
        if (astronauts == 0) return TUIRenderer.COLOR_BRIGHT_RED;
        if (astronauts <= 2) return TUIRenderer.COLOR_RED;
        if (astronauts <= 4) return TUIRenderer.COLOR_YELLOW;
        if (astronauts <= 6) return TUIRenderer.COLOR_BRIGHT_YELLOW;
        return TUIRenderer.COLOR_GREEN;
    }

    public String renderAvailableCommands() {
        return """
                quit    - Exit the game
                ready   - Finish
                """;
    }

    @Override
    public String getStateTitle() {
        return "🦠 EPIDEMIC 🦠";
    }
}