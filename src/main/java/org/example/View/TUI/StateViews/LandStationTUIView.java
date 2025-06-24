package org.example.View.TUI.StateViews;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.AdventureCard.AbandonedStation;
import org.example.Network.DTO.AdventureCardData;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LandStationTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private AbandonedStation card;

    public LandStationTUIView(Game game) {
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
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

        // Enhanced persistent information display
        if (gameSnapshot != null) {
            renderLandingStatusMessage(buffer, player, rightCol, ry++);
        }
    }

    private void renderLandingStatusMessage(TUIScreenBuffer buffer, Player player, int currX, int currY) {
        if (gameSnapshot == null) {
            buffer.writeString(currX, currY, "❌ GameSnapshot is null", TUIRenderer.COLOR_RED);
            return;
        }

        if (gameSnapshot.getCurrentPlayer() == null) {
            buffer.writeString(currX, currY, "❌ Current player is null", TUIRenderer.COLOR_RED);
            return;
        }
        List<String> enoughAstroPlayers = gameSnapshot.getEnoughAstroPlayers();
        List<Player> passedPlayers = gameSnapshot.getPlayersWhoPassed();
        List<String> passedNicknames = new ArrayList<>();
        String currentPlayer = gameSnapshot.getCurrentPlayer().getNickname();
        String terminalPlayer = player.getNickname();

        for (Player passedPlayer : passedPlayers) passedNicknames.add(passedPlayer.getNickname());

        if(currentPlayer.equals(terminalPlayer)){
            buffer.writeString(currX, currY++, "🚀 Do you want to land on the station?", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
        else if(passedNicknames.contains(terminalPlayer)){
            buffer.writeString(currX, currY++, "❌ You've already passed", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
        else if(!enoughAstroPlayers.contains(terminalPlayer)){
            buffer.writeString(currX, currY++, "❌ You don't have enough astros", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }

        int landingIndex = gameSnapshot.getLandingPlayer();
        if(landingIndex == -1){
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
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                ready - Land at the station (requires enough astronauts)
                pass - Skip this station and continue journey
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏭 LAND STATION - Loot the abandoned station! 🏭";
    }
}