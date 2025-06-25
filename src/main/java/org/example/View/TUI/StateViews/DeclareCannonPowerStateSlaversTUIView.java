package org.example.View.TUI.StateViews;

import java.util.Map;

import org.example.AdventureCard.Slavers;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.SlaversTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class DeclareCannonPowerStateSlaversTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStateSlaversTUIView() {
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

        int rightCol = screenWidth / 2 - 30;
        int ry = startY + 1;

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
        }

        int commandsStartX = rightCol + 35;
        int commandsY = ry;
        buffer.writeString(commandsStartX, commandsY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(commandsStartX + 2, commandsY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }

        int infoStartY = Math.max(ry + cardHeight, commandsY) + 2;
        Double currentCannonPower = gameSnapshot.getCannonPower();
        String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        String terminalPlayer = player.getNickname();

        if (currentPlayerNick != null && !player.getNickname().equals(currentPlayerNick)) {
            buffer.writeString(rightCol, infoStartY++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_BLUE);
        }
        else if (currentPlayerNick != null && currentPlayerNick.equals(terminalPlayer)){
            buffer.writeString(rightCol, infoStartY++, "🎯 It's your turn!", TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        if (currentPlayerNick != null && currentPlayerNick.equals(terminalPlayer)) {
            int enemyPower = gameSnapshot.getEnemyPower();
            int singlePower = player.getShip().getSingleEngineStrength();
            currentCannonPower += singlePower;
            buffer.writeString(rightCol, infoStartY++, String.format("🎯 Cannon Power: (%.1f / %d)", currentCannonPower, enemyPower), TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(rightCol, infoStartY++, String.format("🔋 Batteries needed: %d", gameSnapshot.getNeededBatteries()), TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        return "  Color: " + playerData.getPlayerColor() + "\n" +
                "  Credit: " + playerData.getCredit() + "\n" +
                "  Astronauts: " + playerData.getNumAstronaut() + "\n" +
                "  Connectors: " + playerData.getExposedConnectors();
    }

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSlaversCard();
        if (cardData != null && "Slavers".equals(cardData.getCardType())) {
            Slavers tempCard = new Slavers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCredit() != null ? cardData.getCredit() : 0,
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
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
                choose battery <row> <col>             - Select/deselect battery for cannon power
                declare double cannon <row> <col>      - Select/deselect double cannon
                ready                                  - Finish
                quit                                   - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SLAVERS CANNON POWER 🔫";
    }
}
