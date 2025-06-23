package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;
import org.example.View.TUI.AdventureCardViews.MeteorSwarmTUIView;
import org.example.AdventureCard.MeteorSwarm;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.EnumerationType.Direction;
import org.example.EnumerationType.Dimension;

public class DefendBigMeteorTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public DefendBigMeteorTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public DefendBigMeteorTUIView(Game game) {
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
        if (gameSnapshot != null && gameSnapshot.getMeteorSwarmCard() != null) {
            org.example.Network.DTO.AdventureCardData cardData = gameSnapshot.getMeteorSwarmCard();
            if (cardData != null && "MeteorSwarm".equals(cardData.getCardType())) {
                Deque<Meteor> meteors = new LinkedList<>();
                if (cardData.getCardSpecificData() != null && cardData.getCardSpecificData().get("meteors") instanceof java.util.List) {
                    java.util.List<Map<String, Object>> meteorList = (java.util.List<Map<String, Object>>) cardData.getCardSpecificData().get("meteors");
                    for (Map<String, Object> meteorMap : meteorList) {
                        try {
                            Dimension dim = Dimension.valueOf((String) meteorMap.get("dimension"));
                            Direction dir = Direction.valueOf((String) meteorMap.get("direction"));
                            meteors.add(new Meteor(dir, dim));
                        } catch (Exception ignored) {}
                    }
                }
                MeteorSwarm tempCard = new MeteorSwarm(meteors, cardData.getId(), cardData.getLevel());
                MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\r?\n");
                for (String line : cardLines) {
                    if (ry + cardLinesCount < maxY) {
                        buffer.writeString(rightCol, ry + cardLinesCount++, line, TUIRenderer.COLOR_WHITE);
                    }
                }
                cardLinesCount = cardLines.length;
            }
        } else if (game != null && game.getCurrState() instanceof org.example.States.MeteorSwarm.MeteorSwarmState) {
            org.example.States.MeteorSwarm.MeteorSwarmState state = (org.example.States.MeteorSwarm.MeteorSwarmState) game.getCurrState();
            try {
                java.lang.reflect.Field cardField = state.getClass().getField("card");
                MeteorSwarm card = (MeteorSwarm) cardField.get(state);
                if (card != null) {
                    MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
                    String cardArt = cardView.renderCard(card);
                    String[] cardLines = cardArt.split("\r?\n");
                    for (String line : cardLines) {
                        if (ry + cardLinesCount < maxY) {
                            buffer.writeString(rightCol, ry + cardLinesCount++, line, TUIRenderer.COLOR_WHITE);
                        }
                    }
                    cardLinesCount = cardLines.length;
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
                  quit                   - Exit the game
                  ready
                  pass
                  activate
                """;
    }

    @Override
    public String getStateTitle() {
        return "☄️ DEFEND BIG METEOR - Major threat incoming! ☄️";
    }
}
