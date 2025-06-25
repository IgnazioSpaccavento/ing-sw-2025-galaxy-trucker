package org.example.View.TUI.StateViews;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.CircularGameBoardTUIView;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class CargoStationTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private AbandonedStation card;

    public CargoStationTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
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
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(Collectors.toList());
        for (Player enemy : enemies) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
            ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
            String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
            for (String line : enemyShipArt) {
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
            }
            y++;
        }

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot != null && gameSnapshot.getAbandonedStationCard() != null) {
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
            renderCargoManagementStatusMessage(buffer, rightCol, ry++, maxY, player);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private void renderCargoManagementStatusMessage(TUIScreenBuffer buffer, int currX, int currY, int maxY, Player player) {
        int landingPlayer = gameSnapshot.getLandingPlayer();
        if (landingPlayer < 0 || landingPlayer >= gameSnapshot.getRanking().size()) {
            buffer.writeString(currX, currY, "❌ No valid landing player", TUIRenderer.COLOR_RED);
            return;
        }
        String landingNickname = gameSnapshot.getRanking().get(landingPlayer).getKey().getNickname();
        String terminalPlayer = player.getNickname();

        if(landingNickname.equals(terminalPlayer)){
            buffer.writeString(currX, currY++, String.format("📦 Choose among these:"), TUIRenderer.COLOR_BRIGHT_GREEN);
            renderAvailableCargos(buffer, currX, currY++, maxY, player);
        }
        else {
            buffer.writeString(currX, currY, String.format("💭 %s is selecting the cargos...", landingNickname), TUIRenderer.COLOR_BRIGHT_GREEN);
        }
    }
    private void renderAvailableCargos(TUIScreenBuffer buffer, int currX, int currY, int maxY, Player player) {
        List<Color> availableCargos = gameSnapshot.getAvailableCargos();

        if (availableCargos == null || availableCargos.isEmpty()) {
            buffer.writeString(currX, currY++, "😭 No more cargos", TUIRenderer.COLOR_RED);
        }


        for(Color c : availableCargos){
            int cargoY = currY;
            String color = getColorName(c);
            switch (color){
                case "red" -> {
                    buffer.writeString(currX, cargoY++, " 🟥 ", TUIRenderer.COLOR_RED);
                    buffer.writeString(currX, cargoY++, " +4 ", TUIRenderer.COLOR_RED);
                    currX += 5;
                }
                case "yellow" -> {
                    buffer.writeString(currX, cargoY++, " 🟨 ", TUIRenderer.COLOR_BRIGHT_YELLOW);
                    buffer.writeString(currX, cargoY++, " +3 ", TUIRenderer.COLOR_BRIGHT_YELLOW);
                    currX += 5;
                }
                case "green" -> {
                    buffer.writeString(currX, cargoY++, " 🟩 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    buffer.writeString(currX, cargoY++, " +2 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    currX += 5;
                }
                case "blue" -> {
                    buffer.writeString(currX, cargoY++, " 🟦 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    buffer.writeString(currX, cargoY++, " +1 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    currX += 5;
                }
            }
        }
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        return "Unknown";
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
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
    }

    public String renderAvailableCommands() {
        return """
                add cargo <color> <row> <col>       - Add cargo to hold
                remove cargo <color> <row> <col>    - Remove cargo from hold
                ready                               - Finish
                quit                                - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "📦 LOOT THE CARGOS 📦";
    }
}