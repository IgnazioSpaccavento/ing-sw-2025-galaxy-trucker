package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.OpenSpaceTUIView;
import org.example.AdventureCard.OpenSpace;

import java.util.List;
import java.util.stream.Collectors;

public class ActivateEngineStateTUIView implements StateTUIView {
    private String feedbackMessage = "";
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public ActivateEngineStateTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public ActivateEngineStateTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    // Metodo per aggiornare lo snapshot generale (per compatibilità)
    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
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
                .collect(java.util.stream.Collectors.toList());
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
        int cardLinesCount = 0;
        // Carta dello stato (se presente)
        if (gameSnapshot != null && gameSnapshot.getOpenSpaceCard() != null) {
            org.example.Network.DTO.AdventureCardData cardData = gameSnapshot.getOpenSpaceCard();
            if (cardData != null && "OpenSpace".equals(cardData.getCardType())) {
                OpenSpace tempCard = new OpenSpace(cardData.getId(), cardData.getLevel());
                OpenSpaceTUIView cardView = new OpenSpaceTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                cardLinesCount = cardLines.length;
                for (int i = 0; i < cardLines.length && ry + i < maxY; i++) {
                    buffer.writeString(rightCol, ry + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof org.example.States.OpenSpace.OpenSpaceState) {
            org.example.States.OpenSpace.OpenSpaceState state = (org.example.States.OpenSpace.OpenSpaceState) game.getCurrState();
            try {
                java.lang.reflect.Field cardField = state.getClass().getField("card");
                OpenSpace card = (OpenSpace) cardField.get(state);
                if (card != null) {
                    OpenSpaceTUIView cardView = new OpenSpaceTUIView();
                    String cardArt = cardView.renderCard(card);
                    String[] cardLines = cardArt.split("\\r?\\n");
                    cardLinesCount = cardLines.length;
                    for (int i = 0; i < cardLines.length && ry + i < maxY; i++) {
                        buffer.writeString(rightCol, ry + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                    }
                }
            } catch (Exception ignored) {}
        }
        // Padding fisso dopo la carta (es: 17 righe)
        int commandsStartY = ry + Math.max(cardLinesCount, 17);
        buffer.writeString(rightCol, commandsStartY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, commandsStartY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        commandsStartY++;
        buffer.writeString(rightCol, commandsStartY, "[State details coming soon]", TUIRenderer.COLOR_BRIGHT_YELLOW);
    }

    public String renderAvailableCommands() {
        return """
                quit                                                      - Exit the game
                choose double engine <row> <col> + battery <row> <col>    - Choose a double engine and the battery component
                deselect double engine <row> <col> + battery <row> <col>  - Deselect the double engine that you have chosen
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚂 ACTIVATE ENGINE - Power up your ship! 🚂";
    }

    public String renderFeedback() {
        return feedbackMessage;
    }

    public void setFeedback(String message) {
        this.feedbackMessage = message;
    }

    public void clearFeedback() {
        this.feedbackMessage = "";
    }
}
