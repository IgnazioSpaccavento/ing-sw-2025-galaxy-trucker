package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.List;
import java.util.stream.Collectors;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Pirates.BigCannonFireState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;

public class BigCannonFireStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public BigCannonFireStateTUIView(Game game) {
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

        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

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
            buffer.writeString(rightCol, ry++, "It's your turn to fire the big cannon at the pirates!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else {
            buffer.writeString(rightCol, ry++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to fire...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
        // Mostra dettagli carta se disponibili
        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }

        // available commands:
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;
    }

    private String getStatusMessage(BigCannonFireState cannonFireState, Player player) {
        if (cannonFireState.isChooseShipPart() && cannonFireState.isPlayerTurn(player)) {
            return "🔧 Choose which ship part to keep after component destruction!";
        }

        Player currentPlayer = cannonFireState.getCurrentPlayer();
        if (currentPlayer != null && currentPlayer.equals(player)) {
            return "🎯 zwYOUR TURN: Throw dice for cannon fire attack!";
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to throw dice...";
        }

        return "💥 Big cannon fire in progress!";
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

    private int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, BigCannonFireState state) {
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

    private int renderCannonFireInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                     BigCannonFireState state, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "💥 Cannon Fire Attack:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        CannonFire cannonFire = state.getCannonFire();
        if (cannonFire != null) {
            buffer.writeString(startX + 2, currentY++, "Attack Direction: " + cannonFire.getDirection(), TUIRenderer.COLOR_CYAN);
        }

        int diceValue = state.getCurrentDiceValue();
        if (diceValue > 0) {
            buffer.writeString(startX + 2, currentY++, "Dice Roll: " + diceValue, TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            buffer.writeString(startX + 2, currentY++, "Dice not yet thrown", TUIRenderer.COLOR_YELLOW);
        }
        currentY++;

        if (state.isChooseShipPart() && state.isPlayerTurn(player)) {
            buffer.writeString(startX + 2, currentY++, "🔧 Component Destroyed! Choose Ship Part:", TUIRenderer.COLOR_BRIGHT_RED);

            List<List<Point>> shipParts = state.getShipPart();
            if (shipParts != null && !shipParts.isEmpty()) {
                for (int i = 0; i < shipParts.size() && currentY < maxY; i++) {
                    List<Point> part = shipParts.get(i);
                    String partInfo = String.format("  %d. Part with %d components", i, part.size());
                    buffer.writeString(startX + 4, currentY++, partInfo, TUIRenderer.COLOR_WHITE);

                    StringBuilder positions = new StringBuilder("     Positions: ");
                    for (int j = 0; j < Math.min(part.size(), 3); j++) {
                        Point pos = part.get(j);
                        positions.append("(").append(pos.x).append(",").append(pos.y).append(")");
                        if (j < Math.min(part.size(), 3) - 1) positions.append(", ");
                    }
                    if (part.size() > 3) {
                        positions.append("...");
                    }
                    buffer.writeString(startX + 4, currentY++, positions.toString(), TUIRenderer.COLOR_BRIGHT_CYAN);
                }
            }
            currentY++;
        }

        Player currentPlayer = state.getCurrentPlayer();
        if (currentPlayer != null) {
            String playerInfo = "Current Turn: " + currentPlayer.getNickname();
            if (currentPlayer.equals(player)) {
                buffer.writeString(startX + 2, currentY++, "🎯 " + playerInfo + " (YOU)", TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                buffer.writeString(startX + 2, currentY++, "⏳ " + playerInfo, TUIRenderer.COLOR_YELLOW);
            }
        }

        return currentY + 1;
    }

    @Override
    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                throw dices - Roll dice for cannon attack
                choose part ship <index> - Choose ship part to keep
                """;
    }

    @Override
    public String getStateTitle() {
        return "💥 BIG CANNON FIRE - Defend against the attack! 💥";
    }
}
