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

        // --- TURNO E STATO ---
        String currentPlayerNick = gameSnapshot != null && gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey().getNickname() : null;
        int myIndex = -1;
        if (gameSnapshot != null && gameSnapshot.getRanking() != null) {
            for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                if (gameSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    myIndex = i;
                    break;
                }
            }
        }
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        if (currentPlayerNick != null) {
            buffer.writeString(rightCol, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            ry++;
        }
        // Mostra dettagli SOLO se è il tuo turno
        if (gameSnapshot != null && myIndex == gameSnapshot.getCurrentPlayerIndex()) {
            buffer.writeString(rightCol, ry++, "It's your turn to choose whether to attack the pirates!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else {
            buffer.writeString(rightCol, ry++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to choose...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // Info di stato (statusMsg, battle info)
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            String statusMsg = getBattleStatusMessage(gameSnapshot, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderBattleInfo(buffer, rightCol, ry, maxY, gameSnapshot, player);
        }
    }

    private String getBattleStatusMessage(GameStateSnapshot gameSnapshot, Player player) {
        String currentPlayerNick = gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey().getNickname() : null;
        if (currentPlayerNick != null && currentPlayerNick.equals(player.getNickname())) {
            return "🎯 YOUR TURN: Choose to attack the pirates or flee!";
        } else if (currentPlayerNick != null) {
            return "⏳ Waiting for " + currentPlayerNick + " to decide whether to attack...";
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
                                 GameStateSnapshot gameSnapshot, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "⚔️ Battle Decision:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        AdventureCardData cardData = gameSnapshot.getPiratesCard();
        if (cardData != null) {
            buffer.writeString(startX + 2, currentY++, "Pirates Cannon Strength: " + cardData.getCannonStrength(), TUIRenderer.COLOR_RED);
            buffer.writeString(startX + 2, currentY++, "💰 Reward for attacking: " + cardData.getCredit() + " credits", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 2, currentY++, "⏰ Cost for attacking: " + cardData.getLostDays() + " days lost", TUIRenderer.COLOR_YELLOW);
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
