package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for the "Big Cannon Fire" state.
 * <p>
 * This class is responsible for rendering the state where a player (usually the first defeated) must resolve a big cannon fire attack.
 * It displays the player's ship, enemy ships, ship details, cannon fire info, the pirates card, and available commands.
 * </p>
 */
public class BigCannonFireStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new BigCannonFireStateTUIView with no initial game snapshot.
     */
    public BigCannonFireStateTUIView() {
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
     * Renders the Big Cannon Fire state to the provided TUI screen buffer.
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

        int screenWidth = buffer.getWidth();
        int maxY = startY + maxHeight;

        buffer.writeString(2, startY, getStateTitle(), TUIRenderer.COLOR_BRIGHT_PURPLE);

        int leftCol = 2;
        int y = startY + 2;

        buffer.writeString(leftCol, y++, "--- Your Ship ---", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String enemyNickname = entry.getKey();
                if (!enemyNickname.equals(player.getNickname())) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                    String compactInfo = renderCompactEnemyShipFromData(entry.getValue());
                    String[] compactLines = compactInfo.split("\\r?\\n");
                    for (String line : compactLines) {
                        if (y >= maxY) break;
                        buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                    }
                    y++;
                }
            }
        }

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }

        String currentPlayerNick = gameSnapshot.getCurrentPlayer().getNickname();
        String terminalPlayer = player.getNickname();

        if (currentPlayerNick != null && !currentPlayerNick.equals(terminalPlayer)) {
            buffer.writeString(rightCol, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            ry++;
        } else buffer.writeString(rightCol, ry++, "It's your turn to fire the big cannon!", TUIRenderer.COLOR_BRIGHT_CYAN);
        ry++;

        String status = getStatusMessage(player, currentPlayerNick);
        buffer.writeString(rightCol, ry++, status, TUIRenderer.COLOR_BRIGHT_CYAN);

        ry = renderCannonFireInfo(buffer, rightCol, ry++, maxY, player);

        
        ry++;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty() && ry < maxY) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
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
     * Returns a status message about the current player's turn and cannon fire status.
     *
     * @param player the current player
     * @param currentPlayer the nickname of the player whose turn it is
     * @return a string describing the current status
     */
    private String getStatusMessage(Player player, String currentPlayer) {
        String terminalPlayer = player.getNickname();

        if (currentPlayer != null && currentPlayer.equals(terminalPlayer)) {
            
            return "🎯 FIRST DEFEATED TURN: Throw dice for cannon fire attack!";
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer + " to act...";
        }

        return "💥 Big cannon fire in progress!";
    }

    /**
     * Renders the pirates card from the game snapshot.
     *
     * @param buffer the TUI screen buffer to render to
     * @param cardStartX the starting X coordinate for the card
     * @param cardStartY the starting Y coordinate for the card
     * @param maxY the maximum Y coordinate
     * @return the number of lines rendered for the card
     */
    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPiratesCard();

        PiratesTUIView cardView = new PiratesTUIView();
        String cardArt = cardView.renderCardData(cardData);
        String[] cardLines = cardArt.split("\\r?\\n");
        int linesRendered = 0;
        for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
            buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            linesRendered++;
        }

        return linesRendered;
    }

    /**
     * Renders information about the cannon fire attack, including direction, dice, and ship part selection.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @param player the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderCannonFireInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        buffer.writeString(startX, currentY++, "💥 Cannon Fire Attack:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        int dimension = gameSnapshot.getCurrentCannonFireDimension();
        int direction = gameSnapshot.getCurrentCannonFireDirection();
        buffer.writeString(startX + 2, currentY++, ("Attack Direction: " + direction), TUIRenderer.COLOR_CYAN);

        
        buffer.writeString(startX + 2, currentY++, "💥 BIG CANNON - Shield cannot block!", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        int diceValue = gameSnapshot.getDices();
        if (diceValue > 0) {
            buffer.writeString(startX + 2, currentY++, "Dice Roll: " + diceValue, TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            buffer.writeString(startX + 2, currentY++, "Dice not yet thrown", TUIRenderer.COLOR_YELLOW);
        }
        currentY++;

        String terminalPlayer = player.getNickname();
        String currentPlayer = gameSnapshot.getCurrentPlayer().getNickname();
        if (gameSnapshot.getChooseShipPart() && currentPlayer.equals(terminalPlayer)) {
            buffer.writeString(startX + 2, currentY++, "🔧 Component Destroyed! Choose Ship Part:", TUIRenderer.COLOR_BRIGHT_RED);

            List<List<Point>> shipParts = gameSnapshot.getShipParts();
            if (shipParts != null && !shipParts.isEmpty()) {
                for (int i = 0; i < shipParts.size() && currentY < maxY; i++) {
                    List<Point> part = shipParts.get(i);
                    String partInfo = String.format("  %d. Part with %d components", i, part.size());
                    buffer.writeString(startX + 4, currentY++, partInfo, TUIRenderer.COLOR_WHITE);

                    StringBuilder positions = new StringBuilder("     Positions: ");
                    for (int j = 0; j < Math.min(part.size(), 3); j++) {
                        Point pos = part.get(j);
                        positions.append("(").append(pos.x).append(",").append(pos.y).append(")");
                        if (j < Math.min(part.size(), 3) - 1) positions.append(", ");
                    }
                    if (part.size() > 3) {
                        positions.append("...");
                    }
                    buffer.writeString(startX + 4, currentY++, positions.toString(), TUIRenderer.COLOR_BRIGHT_CYAN);
                }
            }
            currentY++;
        }

        return currentY + 1;
    }

    /**
     * Returns a string describing the available commands for this state.
     *
     * @return a string listing available commands
     */
    @Override
    public String renderAvailableCommands() {
        return """
                throw dices                 - Roll dice for cannon attack (FIRST DEFEATED ONLY)
                choose part ship <index>    - Choose ship part to keep
                quit                        - Exit the game
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "💥 BIG CANNON FIRE 💥";
    }
}
