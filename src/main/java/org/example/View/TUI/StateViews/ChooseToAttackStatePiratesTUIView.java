package org.example.View.TUI.StateViews;

import org.example.AdventureCard.OpenSpace;
import org.example.AdventureCard.Pirates;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Pirates.ChooseToAttackState;
import org.example.States.Pirates.PiratesState;
import org.example.View.TUI.AdventureCardViews.OpenSpaceTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ChooseToAttackStatePiratesTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private Pirates card;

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


        String currentPlayerNick = gameSnapshot.getCurrentPlayer().getNickname();
        String terminalPlayer = player.getNickname();

        // right col:
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardheight = 0;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardheight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        ry += 3;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }

        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            String statusMsg = getBattleStatusMessage(gameSnapshot, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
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

        Pirates tempCard = new Pirates(
                cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                new ArrayList<>(),
                cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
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

    @Override
    public String renderAvailableCommands() {
        return """
                pass    - Skip
                ready   - Finish
                quit    - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "⚔️ CHOOSE TO ATTACK PIRATES ⚔️";
    }
}
