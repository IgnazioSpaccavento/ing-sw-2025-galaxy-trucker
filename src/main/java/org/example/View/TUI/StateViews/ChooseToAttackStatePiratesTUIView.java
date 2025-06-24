package org.example.View.TUI.StateViews;

import org.example.AdventureCard.Pirates;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Pirates.ChooseToAttackState;
import org.example.States.Pirates.PiratesState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;

import java.util.List;
import java.util.stream.Collectors;

public class ChooseToAttackStatePiratesTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public ChooseToAttackStatePiratesTUIView(Game game) {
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = currentY;
        // Carta
        ChooseToAttackState attackState = null;
        if (game != null && game.getCurrState() instanceof ChooseToAttackState) {
            attackState = (ChooseToAttackState) game.getCurrState();
        }
        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        } else if (attackState != null && attackState.getCard() != null) {
            cardHeight = renderCardFromState(buffer, rightCol, ry, maxY, attackState);
            ry += cardHeight;
        }
        // Comandi disponibili
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Turn indicator
        if (attackState != null) {
            Player currentPlayer = attackState.getCurrentPlayerObject();
            if (currentPlayer != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + currentPlayer.getNickname() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        }

        // Info di stato (statusMsg, battle info)
        if (attackState != null) {
            String statusMsg = getBattleStatusMessage(attackState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderBattleInfo(buffer, rightCol, ry, maxY, attackState, player);
        }
    }

    private String getBattleStatusMessage(ChooseToAttackState attackState, Player player) {
        Player currentPlayer = attackState.getCurrentPlayerObject();

        if (currentPlayer != null && currentPlayer.equals(player)) {
            return "🎯 YOUR TURN: Choose to attack the pirates or flee!";
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to decide whether to attack...";
        }
        return "";
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPiratesCard();
        if (cardData != null && "Pirates".equals(cardData.getCardType())) {
            Pirates tempCard = new Pirates(
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                    cardData.getCredit() != null ? cardData.getCredit() : 0,
                    new java.util.ArrayList<>(),
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            PiratesTUIView cardView = new PiratesTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    private int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, ChooseToAttackState state) {
        Pirates card = state.getCard();
        if (card != null) {
            PiratesTUIView cardView = new PiratesTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    private int renderBattleInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                 ChooseToAttackState state, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "⚔️ Battle Decision:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        Pirates card = state.getCard();
        if (card != null) {
            buffer.writeString(startX + 2, currentY++, "Pirates Cannon Strength: " + card.getCannonStrength(), TUIRenderer.COLOR_RED);
            buffer.writeString(startX + 2, currentY++, "💰 Reward for attacking: " + state.getCredit() + " credits", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 2, currentY++, "⏰ Cost for attacking: " + state.getLostDays() + " days lost", TUIRenderer.COLOR_YELLOW);
            currentY++;

            buffer.writeString(startX + 2, currentY++, "Choose your strategy:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, "• READY - Attack the pirates (gain credits, lose days)", TUIRenderer.COLOR_WHITE);
            buffer.writeString(startX + 4, currentY++, "• PASS - Flee from the pirates (avoid battle)", TUIRenderer.COLOR_WHITE);
        }

        return currentY + 1;
    }

    @Override
    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                ready - Attack the pirates (gain credits, lose days)
                pass - Flee from the pirates (avoid battle)
                """;
    }

    @Override
    public String getStateTitle() {
        return "⚔️ PIRATES ATTACK - Choose to fight or flee! ⚔️";
    }
}
