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

/**
 * TUI view for displaying the land planet state, including ship status, planet choices,
 * player selections, and available commands. Renders the planet card, player ships,
 * and relevant information for the planet landing phase.
 */
public class LandPlanetTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the land planet phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a LandPlanetTUIView with no initial game snapshot.
     */
    public LandPlanetTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the land planet view.
     *
     * @param gameSnapshot the snapshot of the game state during the land planet phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the land planet state view, including ship status, planet choices, player selections,
     * and available commands.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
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

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param playerData the data of the enemy player's ship
     * @return a string representing the compact summary of the enemy ship
     */
    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        return "  Color: " + playerData.getPlayerColor() + "\n" +
                "  Credit: " + playerData.getCredit() + "\n" +
                "  Astronauts: " + playerData.getNumAstronaut() + "\n" +
                "  Connectors: " + playerData.getExposedConnectors();
    }

    /**
     * Returns a status message for the player's planet selection.
     *
     * @param player the player for whom the status message is generated
     * @return the status message as a string
     */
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

    /**
     * Renders the choices of planets made by players, including passed players.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param startY   the Y coordinate to start rendering
     * @param maxY     the maximum Y position for rendering
     */
    private void renderPlanetChoices(TUIScreenBuffer buffer, int startX, int startY, int maxY) {
        if (gameSnapshot == null || gameSnapshot.getChoices() == null) return;

        Map<Player, Integer> choices = gameSnapshot.getChoices();
        if (choices.isEmpty()) return;

        buffer.writeString(startX + 30, startY++, "🌍 PLANET CHOICES:", TUIRenderer.COLOR_BRIGHT_PURPLE);

        
        Map<Integer, String> planetAssignments = new HashMap<>();
        for (Map.Entry<Player, Integer> entry : choices.entrySet()) {
            Player player = entry.getKey();
            Integer planetIndex = entry.getValue();
            planetAssignments.put(planetIndex, player.getNickname());
        }

        
        for (int i = 0; i < 3; i++) { 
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

        
        if (gameSnapshot.getPassedPlayers() != null && !gameSnapshot.getPassedPlayers().isEmpty()) {
            startY++;
            buffer.writeString(startX, startY++, "⏭️  PASSED PLAYERS:", TUIRenderer.COLOR_BRIGHT_RED);
            for (Player passedPlayer : gameSnapshot.getPassedPlayers()) {
                if (startY >= maxY) break;
                buffer.writeString(startX, startY++, "  " + passedPlayer.getNickname(), TUIRenderer.COLOR_RED);
            }
        }
    }

    /**
     * Renders the planet card from the game snapshot.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param cardStartX  the X coordinate to start rendering the card
     * @param cardStartY  the Y coordinate to start rendering the card
     * @param maxY        the maximum Y position for rendering
     * @return the number of lines rendered for the card
     */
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

    /**
     * Returns a string listing the available commands in the land planet state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                choose planet <index>           - Select a planet to land on
                ready                           - Finish
                quit                            - Exit the game
               """;
    }

    /**
     * Returns the title of the land planet state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🌍 LAND ON A PLANET 🌍";
    }
}
