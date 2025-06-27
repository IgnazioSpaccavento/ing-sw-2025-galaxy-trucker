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
 * TUI view for displaying the planet cargo state, including ship status, cargo management,
 * planet assignments, and available commands. Renders the planet card, player ships,
 * and relevant information for the cargo looting phase.
 */
public class PlanetCargoTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the planet cargo phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a PlanetCargoTUIView with no initial game snapshot.
     */
    public PlanetCargoTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the planet cargo view.
     *
     * @param gameSnapshot the snapshot of the game state during the planet cargo phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the planet cargo state view, including ship status, cargo management, planet assignments,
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
            System.out.println("ERRORE: GameSnapshot non disponibile per PlanetCargoTUIView");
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
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();

                if (nickname.equals(player.getNickname())) {
                    continue;
                }

                if (y >= maxY) break;
                buffer.writeString(startX, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, startX, y, maxY, nickname, playerData);
                y += 4;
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
        if (gameSnapshot.getPlanetsCard() != null) {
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

        String statusMsg = getStatusMessage(player);
        if (!statusMsg.isEmpty()) {
            buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            ry++;
        }

        
        renderPlanetChoices(buffer, rightCol, ry, maxY);
        ry += 6; 

        int index = 0;
        for(int i = 0; i < gameSnapshot.getRanking().size(); i++) {
            if (gameSnapshot.getRanking().get(i).getKey().equals(player.getNickname())) {
                index = i;
            }
        }
        renderAvailableCargos(buffer, rightCol, ry, index);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param buffer     the TUI screen buffer to render to
     * @param x          the X coordinate to start rendering
     * @param y          the Y coordinate to start rendering
     * @param maxY       the maximum Y position for rendering
     * @param nickname   the nickname of the enemy player
     * @param playerData the data of the enemy player's ship
     */
    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;

        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    /**
     * Returns a status message for the player's cargo management or readiness.
     *
     * @param player the player for whom the status message is generated
     * @return the status message as a string
     */
    private String getStatusMessage(Player player) {
        Map<Player, Integer> choices = gameSnapshot.getChoices();

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        String terminalPlayer = player.getNickname();
        if (readyPlayers != null && readyPlayers.contains(terminalPlayer)) {
            return "✅ You are ready! Waiting for other players...";
        }

        int readyCount = readyPlayers != null ? readyPlayers.size() : 0;
        int totalPlayers = choices.size();
        return "🌍 Manage your cargo! Ready players: " + readyCount + "/" + totalPlayers;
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
     * Renders the available cargos for the player based on their planet assignment.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param currX       the X coordinate to start rendering
     * @param currY       the Y coordinate to start rendering
     * @param indexPlayer the index of the player in the ranking
     */
    private void renderAvailableCargos(TUIScreenBuffer buffer, int currX, int currY, int indexPlayer) {
        List<Integer> choices = gameSnapshot.getListChoices();
        if (choices.get(indexPlayer) == null) {
            buffer.writeString(currX, currY, "Nessun pianeta scelto!", TUIRenderer.COLOR_RED);
        } else {
            buffer.writeString(currX, currY, "Your planet:" + choices.get(indexPlayer), TUIRenderer.COLOR_RED);
        }
    }

    /**
     * Returns the emoji representation for a given color name.
     *
     * @param colorName the name of the color
     * @return the emoji string for the color
     */
    private String getColorEmoji(String colorName) {
        return switch (colorName.toLowerCase()) {
            case "red" -> "🟥";
            case "yellow" -> "🟨";
            case "green" -> "🟩";
            case "blue" -> "🟦";
            default -> "⬜";
        };
    }

    /**
     * Returns the color code for a given color name for display purposes.
     *
     * @param colorName the name of the color
     * @return the color code string
     */
    private String getColorCode(String colorName) {
        return switch (colorName.toLowerCase()) {
            case "red" -> TUIRenderer.COLOR_RED;
            case "yellow" -> TUIRenderer.COLOR_BRIGHT_YELLOW;
            case "green" -> TUIRenderer.COLOR_BRIGHT_GREEN;
            case "blue" -> TUIRenderer.COLOR_BRIGHT_BLUE;
            default -> TUIRenderer.COLOR_WHITE;
        };
    }

    /**
     * Returns the color name for a given Color object.
     *
     * @param color the Color object
     * @return the color name as a string
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.BLUE)) return "blue";
        return "unknown";
    }

    /**
     * Returns a string listing the available commands in the planet cargo state.
     *
     * @return the available commands as a string
     */
    @Override
    public String renderAvailableCommands() {
        return """
                quit                                - Exit the game
                add cargo <color> <row> <col>       - Add cargo to hold
                remove cargo <color> <row> <col>    - Remove cargo from hold
                ready                               - Confirm and proceed
                """;
    }

    /**
     * Returns the title of the planet cargo state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🌍 LOOT THE PLANET 🌍";
    }

    /**
     * Renders the planet choices and assignments for all players.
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

        buffer.writeString(startX, startY++, "🌍 PLANET ASSIGNMENTS:", TUIRenderer.COLOR_BRIGHT_PURPLE);

        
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
                planetInfo = String.format("  Planet %d: ⭕ Unassigned", i);
                buffer.writeString(startX, startY++, planetInfo, TUIRenderer.COLOR_YELLOW);
            }
        }
    }
}
