package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedShipTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class LandShipTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public LandShipTUIView() {
        // Costruttore senza parametri
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per LandShipTUIView");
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

        // right column
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        if (gameSnapshot.getAbandonedShipCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }

        // Comandi disponibili
        ry += 5;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_GREEN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Enhanced persistent information display
        if (gameSnapshot.getCurrentPlayer() != null) {
            ry = renderPlayerEligibility(buffer, rightCol, ry, maxY, player);

            // Add recent actions history to make information persistent
            ry = renderRecentActions(buffer, rightCol, ry, maxY);
        }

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

    private AbandonedShip renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedShipCard();

        AbandonedShip tempCard = new AbandonedShip(
                cardData.getNumNeededAstronaut() != null ? cardData.getNumNeededAstronaut() : 0,
                cardData.getReward() != null ? cardData.getReward() : 0,
                cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                cardData.getId(),
                cardData.getLevel()
        );
        AbandonedShipTUIView cardView = new AbandonedShipTUIView();
        String cardArt = cardView.renderCard(tempCard);
        String[] cardLines = cardArt.split("\\r?\\n");
        for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
            buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        return tempCard;
    }

    private int renderPlayerEligibility(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "👨‍🚀 Your ship status:", TUIRenderer.COLOR_BRIGHT_CYAN);

        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        int availableAstronauts = 0;
        for (MutablePair<Component, Point> cabinPair : cabins) {
            Cabine cabin = (Cabine) cabinPair.getKey();
            availableAstronauts += cabin.getNumAstronauts();
        }

        buffer.writeString(startX + 4, currentY++, String.format("Astronauts: %d", availableAstronauts), TUIRenderer.COLOR_WHITE);

        if (gameSnapshot.getAbandonedShipCard() != null) {
            boolean canLand = availableAstronauts >= gameSnapshot.getAbandonedShipCard().getNumNeededAstronaut();
            String eligibilityText = canLand ? "✅ You can land" : "❌ No enough astronauts";
            String eligibilityColor = canLand ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, eligibilityText, eligibilityColor);

            // Status specifico del giocatore - ENHANCED PERSISTENCE
            Player currentPlayer = gameSnapshot.getCurrentPlayer();
            List<Player> playersWhoPassed = gameSnapshot.getPlayersWhoPassed();
            Player playerWhoChose = gameSnapshot.getPlayerWhoChose();

            // Show current turn information persistently
            if (currentPlayer != null) {
                if (currentPlayer.getNickname().equals(player.getNickname())) {
                    buffer.writeString(startX + 4, currentY++, "🚀 YOUR TURN!", TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    buffer.writeString(startX + 4, currentY++, String.format("⏳ %s's turn", currentPlayer.getNickname()), TUIRenderer.COLOR_YELLOW);
                }
            }

            if(playerWhoChose != null){
                if (playerWhoChose.getNickname().equals(player.getNickname()))
                    buffer.writeString(startX + 4, currentY++, "🎯 You chose to land!", TUIRenderer.COLOR_BRIGHT_GREEN);
                else buffer.writeString(startX + 4, currentY++, String.format("🫣 %s chose to land!", playerWhoChose.getNickname()), TUIRenderer.COLOR_BRIGHT_GREEN);
            }

            // Show all players who passed - PERSISTENT LIST
            if (!playersWhoPassed.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "--- Players who passed ---", TUIRenderer.COLOR_BRIGHT_CYAN);
                for(Player p : playersWhoPassed){
                    buffer.writeString(startX + 6, currentY++, String.format("👀 %s passed!", p.getNickname()), TUIRenderer.COLOR_YELLOW);
                }
            }
        }

        return currentY + 1;
    }

    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4) return currentY;

        // Show last action persistently
        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText = "";
            switch (lastAction) {
                case "landShip":
                    actionText = String.format("%s decided to land!", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "passLanding":
                    actionText = String.format("%s passed on landing", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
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
                pass    - Skip
                ready   - Finish
                quit    - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚀 EXPLORE ABANDONED SHIP 🚀";
    }
}