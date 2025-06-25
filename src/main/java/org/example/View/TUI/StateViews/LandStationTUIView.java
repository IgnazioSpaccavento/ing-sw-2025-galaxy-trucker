package org.example.View.TUI.StateViews;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedStation;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class LandStationTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private AbandonedStation card;

    public LandStationTUIView() {
        // Costruttore senza parametri
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per LandStationTUIView");
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Left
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

        // Right
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot.getAbandonedStationCard() != null) {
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

        renderLandingStatusMessage(buffer, player, rightCol, ry++);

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

    private void renderLandingStatusMessage(TUIScreenBuffer buffer, Player player, int currX, int currY) {
        List<String> enoughAstroPlayers = gameSnapshot.getEnoughAstroPlayers();
        List<Player> passedPlayers = gameSnapshot.getPlayersWhoPassed();
        List<String> passedNicknames = new ArrayList<>();
        String currentPlayer = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        String terminalPlayer = player.getNickname();

        if (passedPlayers != null) {
            for (Player passedPlayer : passedPlayers) {
                passedNicknames.add(passedPlayer.getNickname());
            }
        }

        if(currentPlayer != null && currentPlayer.equals(terminalPlayer)){
            buffer.writeString(currX, currY++, "🚀 Do you want to land on the station?", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
        else if(passedNicknames.contains(terminalPlayer)){
            buffer.writeString(currX, currY++, "❌ You've already passed", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
        else if(enoughAstroPlayers != null && !enoughAstroPlayers.contains(terminalPlayer)){
            buffer.writeString(currX, currY++, "❌ You don't have enough astros", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }

        int landingIndex = gameSnapshot.getLandingPlayer();
        if(landingIndex == -1 && currentPlayer != null){
            buffer.writeString(currX, currY++, String.format("💭 %s is choosing..", currentPlayer), TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
    }

    private AbandonedStation renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedStationCard();
        AbandonedStation tempCard = null;

        if (cardData != null && "AbandonedStation".equals(cardData.getCardType())) {
            tempCard = new AbandonedStation(
                    cardData.getNeededAstros() != null ? cardData.getNeededAstros() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCargos() != null ? cardData.getCargos() : new java.util.ArrayList<>(),
                    cardData.getId(),
                    cardData.getLevel()
            );

            AbandonedStationTUIView cardView = new AbandonedStationTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            }
        }

        return tempCard;
    }

    public String renderAvailableCommands() {
        return """
                pass     - Skip 
                ready    - Finish
                quit     - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏭 EXPLORE ABANDONED STATION 🏭";
    }
}