package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PlanetsTUIView;
import org.example.AdventureCard.Planets;
import org.example.Network.DTO.AdventureCardData;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;

public class LandPlanetTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public LandPlanetTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public LandPlanetTUIView(Game game) {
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
        // Carta Planets
        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            AdventureCardData cardData = gameSnapshot.getPlanetsCard();
            if (cardData != null && "Planets".equals(cardData.getCardType())) {
                List<Map<java.awt.Color, Integer>> cargoListRaw = cardData.getCargoForPlanet() != null ? cardData.getCargoForPlanet() : new java.util.ArrayList<>();
                List<HashMap<java.awt.Color, Integer>> cargoList = new java.util.ArrayList<>();
                for (Map<java.awt.Color, Integer> map : cargoListRaw) {
                    cargoList.add(new HashMap<>(map));
                }
                Planets tempCard = new Planets(
                        cardData.getNumPlanets() != null ? cardData.getNumPlanets() : 0,
                        cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                        cargoList,
                        cardData.getId(),
                        cardData.getLevel()
                );
                PlanetsTUIView cardView = new PlanetsTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (String line : cardLines) {
                    if (ry >= maxY) break;
                    buffer.writeString(rightCol, ry++, line, TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof org.example.States.Planets.PlanetsState) {
            org.example.States.Planets.PlanetsState state = (org.example.States.Planets.PlanetsState) game.getCurrState();
            try {
                java.lang.reflect.Field cardField = state.getClass().getDeclaredField("card");
                cardField.setAccessible(true);
                Planets card = (Planets) cardField.get(state);
                if (card != null) {
                    PlanetsTUIView cardView = new PlanetsTUIView();
                    String cardArt = cardView.renderCard(card);
                    String[] cardLines = cardArt.split("\\r?\\n");
                    for (String line : cardLines) {
                        if (ry >= maxY) break;
                        buffer.writeString(rightCol, ry++, line, TUIRenderer.COLOR_WHITE);
                    }
                }
            } catch (Exception ignored) {}
        }
        // Ora ry punta alla prima riga libera dopo la carta
        ry++;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;
        buffer.writeString(rightCol, ry++, "[State details coming soon]", TUIRenderer.COLOR_BRIGHT_YELLOW);
    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                choose planet {integer}
                ready
                pass
                """;
    }

    @Override
    public String getStateTitle() {
        return "🌍 LAND PLANET - Choose your destination! 🌍";
    }
}
