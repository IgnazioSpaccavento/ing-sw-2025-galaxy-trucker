package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.Planets;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.PlanetsTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class LandPlanetTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public LandPlanetTUIView() {
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY, "Game state not available", TUIRenderer.COLOR_RED);
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        int y = currentY;
        buffer.writeString(startX, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;

        buffer.writeString(startX, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        buffer.writeString(startX, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String enemyNickname = entry.getKey();
                if (!enemyNickname.equals(player.getNickname())) {
                    if (y >= maxY) break;
                    buffer.writeString(startX, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                    String compactInfo = renderCompactEnemyShipFromData(entry.getValue());
                    String[] compactLines = compactInfo.split("\\r?\\n");
                    for (String line : compactLines) {
                        if (y >= maxY) break;
                        buffer.writeString(startX, y++, line, TUIRenderer.COLOR_WHITE);
                    }
                    y++;
                }
            }
        }

        buffer.writeString(startX, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight;
        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        ry += 3;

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
            }
        }

        renderPlanetChoices(buffer, startX, ry, maxY);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        return "  Color: " + playerData.getPlayerColor() + "\n" +
                "  Credit: " + playerData.getCredit() + "\n" +
                "  Astronauts: " + playerData.getNumAstronaut() + "\n" +
                "  Connectors: " + playerData.getExposedConnectors();
    }

    private String getPlanetSelectionStatusMessage(Player player) {
        String currentPlayer = gameSnapshot.getCurrentPlayer().getNickname();

        if (currentPlayer != null && currentPlayer.equals(player.getNickname())) {
            Map<Player, Integer> choices = gameSnapshot.getChoices();
            if (choices.containsKey(player)) {
                int chosenPlanet = choices.get(player);
                return String.format("🌍 Chosen planet %d - Type 'ready' to confirm", chosenPlanet);
            } else {
                return "🌍 YOUR TURN: Choose a planet to land on and 'ready', or type just 'ready' ";
            }
        }
        return "⏳ Waiting for " + currentPlayer + " to choose a planet...";
    }

    private void renderPlanetChoices(TUIScreenBuffer buffer, int startX, int startY, int maxY) {
        if (gameSnapshot == null || gameSnapshot.getChoices() == null) return;

        Map<Player, Integer> choices = gameSnapshot.getChoices();
        if (choices.isEmpty()) return;

        buffer.writeString(startX, startY++, "🌍 PLANET CHOICES:", TUIRenderer.COLOR_BRIGHT_PURPLE);

        // Create a map to show which players chose which planets
        Map<Integer, String> planetAssignments = new HashMap<>();
        for (Map.Entry<Player, Integer> entry : choices.entrySet()) {
            Player player = entry.getKey();
            Integer planetIndex = entry.getValue();
            planetAssignments.put(planetIndex, player.getNickname());
        }

        // Display each planet and who chose it
        for (int i = 0; i < 3; i++) { // Assuming max 3 planets
            if (startY >= maxY) break;

            String planetInfo;
            if (planetAssignments.containsKey(i)) {
                String playerName = planetAssignments.get(i);
                planetInfo = String.format("  Planet %d: 🚀 %s", i, playerName);
                buffer.writeString(startX, startY++, planetInfo, TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                planetInfo = String.format("  Planet %d: ⭕ Available", i);
                buffer.writeString(startX, startY++, planetInfo, TUIRenderer.COLOR_YELLOW);
            }
        }

        // Show passed players
        if (gameSnapshot.getPassedPlayers() != null && !gameSnapshot.getPassedPlayers().isEmpty()) {
            startY++;
            buffer.writeString(startX, startY++, "⏭️  PASSED PLAYERS:", TUIRenderer.COLOR_BRIGHT_RED);
            for (Player passedPlayer : gameSnapshot.getPassedPlayers()) {
                if (startY >= maxY) break;
                buffer.writeString(startX, startY++, "  " + passedPlayer.getNickname(), TUIRenderer.COLOR_RED);
            }
        }
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPlanetsCard();
        if (cardData != null && "Planets".equals(cardData.getCardType())) {
            List<HashMap<Color, Integer>> cargoList = new ArrayList<>();
            if (cardData.getCargoPlanet() != null) {
                for (Map<Color, Integer> map : cardData.getCargoPlanet()) {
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

    public String renderAvailableCommands() {
        return """
                choose planet <index>           - Select a planet to land on
                ready                           - Finish
                quit                            - Exit the game
               """;
    }

    @Override
    public String getStateTitle() {
        return "🌍 LAND ON A PLANET 🌍";
    }
}
