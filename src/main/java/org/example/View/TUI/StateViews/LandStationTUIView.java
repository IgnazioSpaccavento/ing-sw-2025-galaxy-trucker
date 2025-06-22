package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.AdventureCard.AbandonedStation;

import java.util.List;
import java.util.stream.Collectors;

public class LandStationTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public LandStationTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public LandStationTUIView(Game game) {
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

        // Renderizza la carta Abandoned Station se disponibile
        if (gameSnapshot != null && gameSnapshot.getAbandonedStationCard() != null) {
            org.example.Network.DTO.AdventureCardData cardData = gameSnapshot.getAbandonedStationCard();
            if (cardData != null && "AbandonedStation".equals(cardData.getCardType())) {
                AbandonedStation tempCard = new AbandonedStation(
                    cardData.getNeededAstros() != null ? cardData.getNeededAstros() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    new java.util.ArrayList<>(), // lista vuota di Color
                    cardData.getId(),
                    cardData.getLevel()
                );
                AbandonedStationTUIView cardView = new AbandonedStationTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\r?\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof org.example.States.AbandonedStation.AbandonedStationState) {
            org.example.States.AbandonedStation.AbandonedStationState state = (org.example.States.AbandonedStation.AbandonedStationState) game.getCurrState();
            try {
                java.lang.reflect.Method getCardMethod = state.getClass().getMethod("getCard");
                AbandonedStation card = (AbandonedStation) getCardMethod.invoke(state);
                if (card != null) {
                    AbandonedStationTUIView cardView = new AbandonedStationTUIView();
                    String cardArt = cardView.renderCard(card);
                    String[] cardLines = cardArt.split("\r?\n");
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
            String[] playerShipArt = playerShipView.renderShip().split("\r?\n");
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
                String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\r?\n");
                for (String line : enemyShipArt) {
                    if (currentY >= maxY) break;
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
                currentY++;
            }
        }

        // Comandi
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\r?\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                ready
                pass
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏭 LAND STATION - Dock at the station! 🏭";
    }
}
