package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;
import org.example.AdventureCard.Pirates;

import java.util.List;
import java.util.stream.Collectors;

public class BigCannonFireStateTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public BigCannonFireStateTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public BigCannonFireStateTUIView(Game game) {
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

        // Titolo
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Calcola la posizione per la carta (metà destra in alto)
        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

        // Renderizza la carta Pirates se disponibile
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            org.example.Network.DTO.AdventureCardData cardData = gameSnapshot.getPiratesCard();
            if (cardData != null && "Pirates".equals(cardData.getCardType())) {
                Pirates tempCard = new Pirates(
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                    cardData.getCredit() != null ? cardData.getCredit() : 0,
                    new java.util.ArrayList<>(), // fire list
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getId(),
                    cardData.getLevel()
                );
                PiratesTUIView cardView = new PiratesTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof org.example.States.Pirates.PiratesState) {
            org.example.States.Pirates.PiratesState state = (org.example.States.Pirates.PiratesState) game.getCurrState();
            try {
                java.lang.reflect.Field cardField = state.getClass().getField("card");
                Pirates card = (Pirates) cardField.get(state);
                if (card != null) {
                    PiratesTUIView cardView = new PiratesTUIView();
                    String cardArt = cardView.renderCard(card);
                    String[] cardLines = cardArt.split("\\r?\\n");
                    for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                        buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                    }
                }
            } catch (Exception ignored) {}
        }

        // Nave del giocatore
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

        // Navi Nemiche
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

        // Comandi
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                defend cannon fire
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "💥 BIG CANNON FIRE - Defend against the attack! 💥";
    }
}
