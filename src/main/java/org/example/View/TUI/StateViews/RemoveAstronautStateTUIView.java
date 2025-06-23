package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.AbandonedShip.AbandonedShipState;
import org.example.States.AbandonedShip.RemoveAstronautState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.AbandonedShipTUIView;
import org.example.AdventureCard.AbandonedShip;

import java.util.List;
import java.util.stream.Collectors;

public class RemoveAstronautStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public RemoveAstronautStateTUIView(Game game) {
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

        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        RemoveAstronautState removeState = null;
        if (game != null && game.getCurrState() instanceof RemoveAstronautState) {
            removeState = (RemoveAstronautState) game.getCurrState();
        }

        if (removeState != null) {
            String statusMsg = getMissionStatusMessage(removeState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(startX, currentY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                currentY++;
            }
        }

        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

        if (gameSnapshot != null && gameSnapshot.getAbandonedShipCard() != null) {
            AdventureCardData cardData = gameSnapshot.getAbandonedShipCard();
            if (cardData != null && "AbandonedShip".equals(cardData.getCardType())) {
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
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof AbandonedShipState) {
            AbandonedShipState state = (AbandonedShipState) game.getCurrState();
            AbandonedShip card = state.getCard();
            if (card != null) {
                AbandonedShipTUIView cardView = new AbandonedShipTUIView();
                String cardArt = cardView.renderCard(card);
                String[] cardLines = cardArt.split("\\r?\\n");

                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        }

        if (currentY < maxY) {
            buffer.writeString(startX, currentY++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
            ShipTUIView playerShipView = new ShipTUIView(player.getShip());
            String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
            for (String line : playerShipArt) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        if (currentY < maxY && game != null) {
            buffer.writeString(startX, currentY++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
            List<Player> enemies = game.getPlayers().stream()
                    .filter(p -> !p.getNickname().equals(player.getNickname()))
                    .collect(Collectors.toList());

            for (Player enemy : enemies) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
                ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
                String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (currentY >= maxY) break;
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
                currentY++;
            }
        }


        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
    }

    private String getMissionStatusMessage(RemoveAstronautState removeState, Player player) {
        Player landingPlayer = removeState.getPlayerWhoChose();
        int removed = removeState.getAstronautRemoved();
        int needed = removeState.getAstronautNeeded();

        if (landingPlayer != null && landingPlayer.equals(player)) {
            if (removeState.isRemovalComplete()) {
                return "✅ Ready to confirm removal! (" + removed + "/" + needed + " selected)";
            } else {
                int remaining = needed - removed;
                return "🎯 Select " + remaining + " more astronaut(s) to remove (" + removed + "/" + needed + ")";
            }
        } else if (landingPlayer != null) {
            return "⏳ " + landingPlayer.getNickname() + " is removing astronauts (" + removed + "/" + needed + ")";
        }
        return "";
    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                ready
                choose cabin
                """;
    }

    @Override
    public String getStateTitle() {
        return "👨‍🚀 REMOVE ASTRONAUT - Choose who to remove! 👨‍🚀";
    }
}