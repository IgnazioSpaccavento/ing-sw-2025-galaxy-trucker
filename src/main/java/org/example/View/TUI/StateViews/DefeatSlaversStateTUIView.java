package org.example.View.TUI.StateViews;

import java.util.Map;

import org.example.AdventureCard.Slavers;
import org.example.AdventureCard.Smugglers;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.SlaversTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class DefeatSlaversStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public DefeatSlaversStateTUIView() {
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

        // Colonna sinistra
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
                String enemyNickname = entry.getKey();
                if (!enemyNickname.equals(player.getNickname())) {
                    if (y >= maxY) break;
                    buffer.writeString(startX, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                    String compactInfo = renderCompactEnemyShipFromData(entry.getValue());
                    String[] compactLines = compactInfo.split("\\r?\\n");
                    for (String line : compactLines) {
                        if (y >= maxY) break;
                        buffer.writeString(startX, y++, line, TUIRenderer.COLOR_WHITE);
                    }
                    y++;
                }
            }
        }

        buffer.writeString(startX, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        ry += 3;

        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        if (gameSnapshot != null) {
            String statusMsg = getDefeatStatusMessage(gameSnapshot, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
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

    private String getDefeatStatusMessage(GameStateSnapshot gameSnapshot, Player player) {
        String currentPlayer = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        String terminalPlayer = player.getNickname();

        if (currentPlayer != null && currentPlayer.equals(terminalPlayer)) {
            int astronautsToRemove = gameSnapshot.getLostAstronauts();
            int removedAstronauts = gameSnapshot.getRemovedAstronauts();
            return String.format("Astronauts removed: (%d / %d)", removedAstronauts, astronautsToRemove);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer + " to manage astronaut losses...";
        }
        return "";
    }

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSlaversCard();
        if (cardData != null && "Slavers".equals(cardData.getCardType())) {
            Slavers tempCard = new Slavers(
                    cardData.getNumLostAstronauts(),
                    cardData.getLostDays(),
                    cardData.getCredit(),
                    cardData.getCannonStrength(),
                    cardData.getId(),
                    cardData.getLevel()
            );
            SlaversTUIView cardView = new SlaversTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    public String renderAvailableCommands() {
        return """
                remove astronaut <row> <col>    - Remove astronaut from cabin (row, col)
                add astronaut <row> <col>       - Add astronaut back to cabin (row, col)
                ready                           - Finish
                quit                            - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "💀 DEFEAT BY SLAVERS 💀";
    }
}
