package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Planets.PlanetCargo;
import org.example.States.Planets.PlanetsState;
import org.example.States.Planets.LandPlanet;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PlanetsTUIView;
import org.example.AdventureCard.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LandPlanetTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private Planets card;

    public LandPlanetTUIView(Game game) {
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

        // Right
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }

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
            String statusMsg = getPlanetSelectionStatusMessage(player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
        }
    }

    private String getPlanetSelectionStatusMessage(Player player) {
        String currentPlayer = gameSnapshot.getCurrentPlayer().getNickname();
        String terminalPlayer = player.getNickname();

        if (currentPlayer != null && currentPlayer.equals(terminalPlayer)) {
            Map<Player, Integer> choices = gameSnapshot.getChoices();
            if (choices.containsKey(player)) {
                int chosenPlanet = choices.get(player);
                return String.format("🌍 Chosen planet %d - Type 'ready' to confirm", chosenPlanet);
            } else {
                return "🌍 YOUR TURN: Choose a planet to land on, or type 'pass' ";
            }
        }
        return "⏳ Waiting for " + currentPlayer + " to choose a planet...";
    }


    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPlanetsCard();
        if (cardData != null && "Planets".equals(cardData.getCardType())) {
            List<HashMap<Color, Integer>> cargoList = new ArrayList<>();
            if (cardData.getCargoForPlanet() != null) {
                for (Map<Color, Integer> map : cardData.getCargoForPlanet()) {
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

    private void renderAvailableCargos(TUIScreenBuffer buffer, int currX, int currY, int maxY, Player player) {
        List<Color> availableCargos = gameSnapshot.getAvailableCargos();

        if (availableCargos == null || availableCargos.isEmpty()) {
            buffer.writeString(currX, currY++, "😭 No more cargos", TUIRenderer.COLOR_RED);
        }

        for(Color c : availableCargos){
            int cargoY = currY;
            String color = getColorName(c);
            switch (color){
                case "red" -> {
                    buffer.writeString(currX, cargoY++, " 🟥 ", TUIRenderer.COLOR_RED);
                    buffer.writeString(currX, cargoY++, " +4 ", TUIRenderer.COLOR_RED);
                    currX += 5;
                }
                case "yellow" -> {
                    buffer.writeString(currX, cargoY++, " 🟨 ", TUIRenderer.COLOR_BRIGHT_YELLOW);
                    buffer.writeString(currX, cargoY++, " +3 ", TUIRenderer.COLOR_BRIGHT_YELLOW);
                    currX += 5;
                }
                case "green" -> {
                    buffer.writeString(currX, cargoY++, " 🟩 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    buffer.writeString(currX, cargoY++, " +2 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    currX += 5;
                }
                case "blue" -> {
                    buffer.writeString(currX, cargoY++, " 🟦 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    buffer.writeString(currX, cargoY++, " +1 ", TUIRenderer.COLOR_BRIGHT_GREEN);
                    currX += 5;
                }
            }
        }
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        return "Unknown";
    }

    public String renderAvailableCommands() {
        return """
                quit                            - Exit the game
                choose planet <planet_number>   - Select a planet to land on
                ready                           - Confirm your planet choice
                pass                            - Skip planet selection this turn
                """;
    }

    @Override
    public String getStateTitle() {
        return "🌍 LAND PLANET - Choose your destination! 🌍";
    }
}
