package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedStation;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for the "Cargo Station" state (Abandoned Station card).
 * <p>
 * This class is responsible for rendering the state where players loot cargos from an abandoned station.
 * It displays the player's ship, enemy ships, ship details, available cargos, the abandoned station card, and available commands.
 * </p>
 */
public class CargoStationTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new CargoStationTUIView with no initial game snapshot.
     */
    public CargoStationTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the current game state snapshot to be rendered.
     *
     * @param gameSnapshot the current {@link GameStateSnapshot} containing all relevant game data
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the Cargo Station state to the provided TUI screen buffer.
     *
     * @param buffer   the {@link TUIScreenBuffer} to render to
     * @param player   the current {@link Player} viewing the state
     * @param startY   the starting Y coordinate for rendering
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
        if (gameSnapshot.getAbandonedStationCard() != null) {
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
            renderCargoManagementStatusMessage(buffer, rightCol, ry++, maxY, player);
        }

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param playerData the data of the enemy ship
     * @return a string representing the compact summary of the enemy ship
     */
    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        return "  Color: " + playerData.getPlayerColor() + "\n" +
                "  Credit: " + playerData.getCredit() + "\n" +
                "  Astronauts: " + playerData.getNumAstronaut() + "\n" +
                "  Connectors: " + playerData.getExposedConnectors();
    }

    /**
     * Renders a status message about cargo management for the current player.
     *
     * @param buffer the TUI screen buffer to render to
     * @param currX  the starting X coordinate
     * @param currY  the starting Y coordinate
     * @param maxY   the maximum Y coordinate
     * @param player the current player
     */
    private void renderCargoManagementStatusMessage(TUIScreenBuffer buffer, int currX, int currY, int maxY, Player player) {
        int landingPlayer = gameSnapshot.getLandingPlayer();
        if (landingPlayer < 0 || gameSnapshot.getRanking() == null || landingPlayer >= gameSnapshot.getRanking().size()) {
            buffer.writeString(currX, currY, "❌ No valid landing player", TUIRenderer.COLOR_RED);
            return;
        }
        String landingNickname = gameSnapshot.getRanking().get(landingPlayer).getKey().getNickname();
        String terminalPlayer = player.getNickname();

        if(landingNickname.equals(terminalPlayer)){
            buffer.writeString(currX, currY++, String.format("📦 Choose among these:"), TUIRenderer.COLOR_BRIGHT_GREEN);
            renderAvailableCargos(buffer, currX, currY++, maxY, player);
        }
        else {
            buffer.writeString(currX, currY, String.format("💭 %s is selecting the cargos...", landingNickname), TUIRenderer.COLOR_BRIGHT_GREEN);
        }
    }

    /**
     * Renders the available cargos for the player to choose from.
     *
     * @param buffer the TUI screen buffer to render to
     * @param currX  the starting X coordinate
     * @param currY  the starting Y coordinate
     * @param maxY   the maximum Y coordinate
     * @param player the current player
     */
    private void renderAvailableCargos(TUIScreenBuffer buffer, int currX, int currY, int maxY, Player player) {
        List<Color> availableCargos = gameSnapshot.getAvailableCargos();

        if (availableCargos == null || availableCargos.isEmpty()) {
            buffer.writeString(currX, currY++, "😭 No more cargos", TUIRenderer.COLOR_RED);
        } else {
            for(Color c : availableCargos) {
                int cargoY = currY;
                String color = getColorName(c);
                switch (color) {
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
    }

    /**
     * Returns the color name as a string for a given {@link Color} object.
     *
     * @param color the color object
     * @return the color name as a string
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        return "Unknown";
    }

    /**
     * Renders the abandoned station card from the game snapshot.
     *
     * @param buffer the TUI screen buffer to render to
     * @param cardStartX the starting X coordinate for the card
     * @param cardStartY the starting Y coordinate for the card
     * @param maxY the maximum Y coordinate
     * @return the number of lines rendered for the card
     */
    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedStationCard();
        AbandonedStation tempCard;

        if (cardData != null && "AbandonedStation".equals(cardData.getCardType())) {
            tempCard = new AbandonedStation(
                    cardData.getNeededAstros() != null ? cardData.getNeededAstros() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCargos() != null ? cardData.getCargos() : new java.util.ArrayList<>(),
                    cardData.getId(),
                    cardData.getLevel()
            );

            AbandonedStationTUIView cardView = new AbandonedStationTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
                linesRendered++;
            }
            return linesRendered;

        }
        return 0;
    }

    /**
     * Returns a string describing the available commands for this state.
     *
     * @return a string listing available commands
     */
    public String renderAvailableCommands() {
        return """
                add cargo <color> <row> <col>       - Add cargo to hold
                remove cargo <color> <row> <col>    - Remove cargo from hold
                ready                               - Finish
                quit                                - Exit the game
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "📦 LOOT THE CARGOS 📦";
    }
}