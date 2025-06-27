package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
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
 * TUI view for the "Declare Cannon Power (Pirates)" state.
 * <p>
 * This class is responsible for rendering the state where a player must declare their cannon power and select batteries/cannons for the pirates battle.
 * It displays the player's ship, enemy ships, ship details, cannon/battery info, the pirates card, and available commands.
 * </p>
 */
public class DeclareCannonPowerStatePiratesTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new DeclareCannonPowerStatePiratesTUIView with no initial game snapshot.
     */
    public DeclareCannonPowerStatePiratesTUIView() {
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
     * Renders the Declare Cannon Power (Pirates) state to the provided TUI screen buffer.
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
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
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

        Double currentCannonPower = gameSnapshot.getCannonPower();
        String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        String terminalPlayer = player.getNickname();

        if (currentPlayerNick != null && !player.getNickname().equals(currentPlayerNick)) {
            buffer.writeString(rightCol-5, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_BLUE);
            ry++;
        }
        else if (player.getNickname().equals(currentPlayerNick)){
            buffer.writeString(rightCol-5, ry++, "🎯 It's your turn!", TUIRenderer.COLOR_BRIGHT_GREEN);
            ry++;
        }
        if (currentCannonPower != null) {
            int enemyPower = gameSnapshot.getEnemyPower();
            int singlePower = player.getShip().getSingleEngineStrength();
            currentCannonPower += singlePower;
            buffer.writeString(rightCol+4, ry++, String.format("🎯 Cannon Power: (%.1f / %d)", currentCannonPower, enemyPower), TUIRenderer.COLOR_BRIGHT_CYAN);
            ry++;
            buffer.writeString(rightCol+4, ry++, String.format("🔋 Batteries needed: %d", gameSnapshot.getNeededBatteries()), TUIRenderer.COLOR_BRIGHT_CYAN);
            ry++;
        }

        if (currentPlayerNick != null && currentPlayerNick.equals(terminalPlayer)) {
            List<MutablePair<Component, Point>> cannons = player.getShip().getComponentType(DoubleCannon.class);
            if (!cannons.isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, "Your double cannons:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < cannons.size(); i++) {
                    DoubleCannon cannon = (DoubleCannon) cannons.get(i).getKey();
                    Point pos = cannons.get(i).getValue();

                    String direction;
                    if(cannon.getFront() == ConnectionType.FUNCTION)
                        direction = "↑";
                    else if(cannon.getRight() == ConnectionType.FUNCTION)
                        direction = "→";
                    else if(cannon.getBack() == ConnectionType.FUNCTION)
                        direction = "↓";
                    else direction = "←";
                    String cannonInfo = String.format("  %d. Cannon at (%d,%d) - Power: %s", i, pos.x, pos.y, direction);
                    buffer.writeString(rightCol + 4, ry++, cannonInfo, TUIRenderer.COLOR_WHITE);
                }
            } else buffer.writeString(rightCol-5, ry++, "You don't have any double cannon...", TUIRenderer.COLOR_RED);
            ry++;

            List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
            if (!batteries.isEmpty()) {
                buffer.writeString(rightCol-4, ry++, "Available batteris:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < batteries.size() && ry < maxY; i++) {
                    BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                    Point pos = batteries.get(i).getValue();
                    String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d", i, pos.x, pos.y, battery.getAvailability());
                    buffer.writeString(rightCol + 4, ry++, batteryInfo, TUIRenderer.COLOR_WHITE);
                }
            } else buffer.writeString(rightCol-4, ry++, "You ran out of battery...", TUIRenderer.COLOR_RED);
            ry++;


            int enemyPower = gameSnapshot.getEnemyPower();
            double singleCannonPower = player.getShip().getSingleCannonStrength();
            buffer.writeString(rightCol, ry++, String.format("Single Cannons Power: (%.1f)", singleCannonPower), TUIRenderer.COLOR_GREEN);
            buffer.writeString(rightCol, ry++, String.format("Purple Alien Bonus: (+%d)", player.getShip().getPurpleAlien()), TUIRenderer.COLOR_PURPLE);

            ry++;
            if (currentCannonPower != null) {
                if (currentCannonPower > enemyPower) {
                    buffer.writeString(rightCol, ry++, "You are WINNING this battle!", TUIRenderer.COLOR_BRIGHT_GREEN);
                } else if (currentCannonPower < enemyPower) {
                    buffer.writeString(rightCol, ry++, "You are LOSING this battle!", TUIRenderer.COLOR_BRIGHT_RED);
                } else {
                    buffer.writeString(rightCol, ry++, "You are TIED with the enemy!", TUIRenderer.COLOR_BRIGHT_YELLOW);
                }
            }
        }

        if (gameSnapshot != null && gameSnapshot.getDefeatedPlayers() != null && !gameSnapshot.getDefeatedPlayers().isEmpty()) {
            buffer.writeString(rightCol, ry++, "💀 Defeated Players:", TUIRenderer.COLOR_BRIGHT_RED);
            for (String defeated : gameSnapshot.getDefeatedPlayers()) {
                buffer.writeString(rightCol + 2, ry++, defeated, TUIRenderer.COLOR_RED);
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
     * Returns a string describing the available commands for this state.
     *
     * @return a string listing available commands
     */
    @Override
    public String renderAvailableCommands() {
        return """
                choose battery <row> <col>             - Select/deselect battery
                declare double cannon <row> <col>   - Select/deselect cannon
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
        return "🔫 PIRATES CANNON POWER 🔫";
    }
}
