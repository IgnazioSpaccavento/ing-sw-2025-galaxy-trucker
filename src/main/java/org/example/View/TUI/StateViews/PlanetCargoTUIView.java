package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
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
import org.example.View.TUI.CircularGameBoardTUIView;

public class PlanetCargoTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private Planets card;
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

        // Left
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
        int ry = startY + 1;

        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;}


        // Available commands:
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        if (gameSnapshot != null) {
            String statusMsg = getStatusMessage(player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            renderAvailableCargos(buffer, rightCol, ry);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String getStatusMessage(Player player) {
        Map<Player, Integer> choices = gameSnapshot.getChoices();
        if (!choices.containsKey(player)) {
            return "⚠️ You must choose a planet before managing cargo!";
        }

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        String terminalPlayer = player.getNickname();
        if (readyPlayers.contains(terminalPlayer)) {
            return "✅ You are ready! Waiting for other players...";
        }

        int readyCount = readyPlayers.size();
        int totalPlayers = choices.size();
        return "🌍 Manage your cargo! Ready players: " + readyCount + "/" + totalPlayers;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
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
        }
    }


    private void renderAvailableCargos(TUIScreenBuffer buffer, int currX, int currY) {
        List<Map<Color, Integer>> colorForPlanet = gameSnapshot.getCargoPlanet();

        if (colorForPlanet == null || colorForPlanet.isEmpty()) return;

        for (int planetIndex = 0; planetIndex < colorForPlanet.size(); planetIndex++) {
            Map<Color, Integer> planetCargos = colorForPlanet.get(planetIndex);
            int currentRowY = currY + planetIndex;
            int currentX = currX;

            buffer.writeString(currentX, currentRowY, String.format("Planet %d: ", planetIndex + 1),
                    TUIRenderer.COLOR_BRIGHT_CYAN);
            currentX += 12;

            for (Map.Entry<Color, Integer> entry : planetCargos.entrySet()) {
                Color color = entry.getKey();
                Integer quantity = entry.getValue();

                if (quantity <= 0) continue;

                String colorName = getColorName(color);
                String emoji = getColorEmoji(colorName);
                String colorCode = getColorCode(colorName);

                for (int i = 0; i < quantity; i++) {
                    buffer.writeString(currentX, currentRowY, emoji, colorCode);
                    currentX += 2;
                }

                currentX += 1;
            }
        }
    }

    private String getColorEmoji(String colorName) {
        return switch (colorName.toLowerCase()) {
            case "red" -> "🟥";
            case "yellow" -> "🟨";
            case "green" -> "🟩";
            case "blue" -> "🟦";
            default -> "⬜";
        };
    }

    private String getColorCode(String colorName) {
        return switch (colorName.toLowerCase()) {
            case "red" -> TUIRenderer.COLOR_RED;
            case "yellow" -> TUIRenderer.COLOR_BRIGHT_YELLOW;
            case "green" -> TUIRenderer.COLOR_BRIGHT_GREEN;
            case "blue" -> TUIRenderer.COLOR_BRIGHT_BLUE;
            default -> TUIRenderer.COLOR_WHITE;
        };
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.BLUE)) return "blue";
        return "unknown";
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
        return "🌍 LOOT THE PLANET 🌍";
    }
}
