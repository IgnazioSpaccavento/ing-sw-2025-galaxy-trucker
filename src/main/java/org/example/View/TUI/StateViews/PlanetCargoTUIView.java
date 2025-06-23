package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

import org.example.AdventureCard.Planets;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Planets.PlanetCargo;
import org.example.States.Planets.PlanetsState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PlanetsTUIView;

public class PlanetCargoTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public PlanetCargoTUIView(Game game) {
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
        PlanetCargo planetCargoState = null;
        if (game != null && game.getCurrState() instanceof PlanetCargo) {
            planetCargoState = (PlanetCargo) game.getCurrState();
        }
        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        } else if (planetCargoState != null && planetCargoState.getCard() != null) {
            cardHeight = renderCardFromState(buffer, rightCol, ry, maxY, planetCargoState);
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

        if (planetCargoState != null) {
            String statusMsg = getStatusMessage(planetCargoState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderPlanetCargoInfo(buffer, rightCol, ry, maxY, planetCargoState, player);
        }
    }

    private String getStatusMessage(PlanetCargo planetCargoState, Player player) {
        if (!planetCargoState.hasPlayerChosenPlanet(player)) {
            return "⚠️ You must choose a planet before managing cargo!";
        }

        if (planetCargoState.isPlayerReady(player)) {
            return "✅ You are ready! Waiting for other players...";
        }

        int readyCount = planetCargoState.getReadyPlayers().size();
        int totalPlayers = planetCargoState.getChoices().size();
        return "🌍 Manage your cargo! Ready players: " + readyCount + "/" + totalPlayers;
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPlanetsCard();
        if (cardData != null && "Planets".equals(cardData.getCardType())) {
            List<HashMap<Color, Integer>> cargoList = new ArrayList<>();
            if (cardData.getCargoForPlanet() != null) {
                for (java.util.Map<Color, Integer> map : cardData.getCargoForPlanet()) {
                    cargoList.add(new HashMap<>(map));
                }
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
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    private int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, PlanetCargo state) {
        Planets card = state.getCard();
        if (card != null) {
            PlanetsTUIView cardView = new PlanetsTUIView();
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

    private int renderPlanetCargoInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, PlanetCargo state, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🌍 Planet Cargo Management:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        if (state.hasPlayerChosenPlanet(player)) {
            Integer planetChoice = state.getPlayerPlanetChoice(player);
            buffer.writeString(startX + 2, currentY++, "Selected Planet: " + (planetChoice + 1), TUIRenderer.COLOR_CYAN);

            Planets card = state.getCard();
            if (card != null && planetChoice != null && planetChoice < card.getCargoPlanet().size()) {
                HashMap<Color, Integer> planetCargo = card.getCargoPlanet().get(planetChoice);
                buffer.writeString(startX + 2, currentY++, "Available Cargo:", TUIRenderer.COLOR_CYAN);

                for (Color color : planetCargo.keySet()) {
                    int quantity = planetCargo.get(color);
                    if (quantity > 0) {
                        String emoji = getColorEmoji(color);
                        String cargoInfo = String.format("  %s %s: %d available", emoji, getColorName(color), quantity);
                        buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);
                    }
                }
            }
            currentY++;
        }

        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);
        if (!cargoHolds.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Your Cargo Holds:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < cargoHolds.size() && currentY < maxY; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point pos = cargoHolds.get(i).getValue();
                String cargoInfo = String.format("  %d. CargoHold at (%d,%d) - %s - Space: %d/%d",
                        i, pos.x, pos.y,
                        cargoHold.getSpecial() ? "Special" : "Normal",
                        cargoHold.getCargo().size(), cargoHold.getAvailableSpace());
                buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);

                if (!cargoHold.getCargo().isEmpty()) {
                    String contents = formatCargoHoldContents(cargoHold);
                    buffer.writeString(startX + 6, currentY++, "Contents: " + contents, TUIRenderer.COLOR_GREEN);
                }
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No cargo holds available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        List<Player> readyPlayers = state.getReadyPlayers();
        if (!readyPlayers.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Ready Players:", TUIRenderer.COLOR_CYAN);
            for (Player readyPlayer : readyPlayers) {
                buffer.writeString(startX + 4, currentY++, "✅ " + readyPlayer.getNickname(), TUIRenderer.COLOR_GREEN);
            }
        }

        return currentY + 1;
    }

    private String formatCargoHoldContents(CargoHold cargoHold) {
        if (cargoHold.getCargo().isEmpty()) {
            return "Empty";
        }

        java.util.Map<Color, Long> cargoCount = cargoHold.getCargo().stream()
                .collect(java.util.stream.Collectors.groupingBy(color -> color, java.util.stream.Collectors.counting()));

        return cargoCount.entrySet().stream()
                .map(entry -> getColorEmoji(entry.getKey()) + " x" + entry.getValue())
                .collect(java.util.stream.Collectors.joining(", "));
    }

    private String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.YELLOW)) return "🟨";
        if (color.equals(Color.WHITE)) return "⚪";
        if (color.equals(Color.BLACK)) return "⚫";
        return "🔳";
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.BLACK)) return "Black";
        return "Unknown";
    }

    @Override
    public String renderAvailableCommands() {
        return """
                quit                                - Exit the game
                add cargo <color> <row> <col>       - Add cargo to hold
                remove cargo <color> <row> <col>    - Remove cargo from hold
                ready                               - Confirm and proceed
                """;
    }

    @Override
    public String getStateTitle() {
        return "🌍 PLANET CARGO - Manage your resources! 🌍";
    }
}
