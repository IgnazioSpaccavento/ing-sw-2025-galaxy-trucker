package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.AdventureCard.Smugglers;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.CargoHoldData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for the "Defeat by Smugglers" state.
 * <p>
 * This class is responsible for rendering the state where a player must manage the consequences of being defeated by smugglers.
 * It displays the player's ship, enemy ships, ship details, the smugglers card, spoils management info, recent actions, and available commands.
 * </p>
 */
public class DefeatSmugglersStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new DefeatSmugglersStateTUIView with no initial game snapshot.
     */
    public DefeatSmugglersStateTUIView() {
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
     * Renders the Defeat by Smugglers state to the provided TUI screen buffer.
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
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight;
        if (gameSnapshot.getSmugglersCard() != null) {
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
            ry = renderDefeatStatusMessage(buffer, rightCol, ry, maxY, player);
            ry = renderVictorySpoilsInfo(buffer, rightCol, ry, maxY, player);
            ry = renderRecentActions(buffer, rightCol, ry, maxY);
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
     * Renders the smugglers card from the game snapshot.
     *
     * @param buffer the TUI screen buffer to render to
     * @param cardStartX the starting X coordinate for the card
     * @param cardStartY the starting Y coordinate for the card
     * @param maxY the maximum Y coordinate
     * @return the number of lines rendered for the card
     */
    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSmugglersCard();
        if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
            Smugglers tempCard = new Smugglers(
                    cardData.getLostCargo(),
                    cardData.getLostDays(),
                    new ArrayList<>(cardData.getCargo()),
                    cardData.getCannonStrength(),
                    cardData.getId(),
                    cardData.getLevel()
            );
            SmugglersTUIView cardView = new SmugglersTUIView();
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
     * Renders the defeat status message for the current player.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @param player the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderDefeatStatusMessage(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null) {
            if (currentPlayer.getNickname().equals(player.getNickname())) {
                buffer.writeString(startX, currentY++, "🎯 YOUR TURN: Manage defeat consequences...", TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                buffer.writeString(startX, currentY++, String.format("⏳ %s is managing defeat...", currentPlayer.getNickname()), TUIRenderer.COLOR_YELLOW);
            }
        }

        return currentY + 1;
    }

    /**
     * Renders information about the spoils the player must manage after defeat.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @param player the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderVictorySpoilsInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname())) {
            buffer.writeString(startX, currentY++, "🎁 Defeat Spoils Management:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            currentY++;

            currentY = renderSpoilsProgress(buffer, startX, currentY, maxY);

            currentY = renderCargoHoldsInfo(buffer, startX, currentY, maxY, player);

            currentY = renderBatteriesInfo(buffer, startX, currentY, maxY, player);

            buffer.writeString(startX, currentY++, "📝 Instructions:", TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(startX + 2, currentY++, "• Remove required cargo and batteries as spoils", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 2, currentY++, "• Use 'add' commands to restore items if needed", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 2, currentY++, "• Use 'ready' when finished managing spoils", TUIRenderer.COLOR_GREEN);
        } else {
            if (currentPlayer != null) {
                buffer.writeString(startX + 2, currentY++, String.format("%s is removing lost cargos", currentPlayer.getNickname()), TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    /**
     * Renders the progress of spoils removal (cargo and batteries).
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @return the updated Y coordinate after rendering
     */
    private int renderSpoilsProgress(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 8) return currentY;

        List<Color> cargoToRemove = gameSnapshot.getCargoToRemove();
        List<Color> removedCargos = gameSnapshot.getRemovedCargos();
        int batteriesToRemove = gameSnapshot.getBatteriesToRemove();
        int removedBatteries = gameSnapshot.getRemovedBatteries();

        buffer.writeString(startX + 2, currentY++, "📊 Spoils Progress:", TUIRenderer.COLOR_BRIGHT_CYAN);

        if (cargoToRemove != null && !cargoToRemove.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Cargo to remove:", TUIRenderer.COLOR_RED);
            String cargoList = cargoToRemove.stream()
                    .map(this::getColorName)
                    .collect(Collectors.joining(", "));
            buffer.writeString(startX + 6, currentY++, cargoList, TUIRenderer.COLOR_WHITE);
        }

        if (removedCargos != null && !removedCargos.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Cargo removed:", TUIRenderer.COLOR_YELLOW);
            String removedList = removedCargos.stream()
                    .map(this::getColorName)
                    .collect(Collectors.joining(", "));
            buffer.writeString(startX + 6, currentY++, removedList, TUIRenderer.COLOR_WHITE);
        }

        buffer.writeString(startX + 4, currentY++, String.format("Batteries to remove: %d", batteriesToRemove),
                batteriesToRemove > 0 ? TUIRenderer.COLOR_RED : TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, String.format("Batteries removed: %d", removedBatteries), TUIRenderer.COLOR_WHITE);

        boolean canFinish = (cargoToRemove == null || cargoToRemove.isEmpty()) && batteriesToRemove == 0;
        if (canFinish) {
            buffer.writeString(startX + 4, currentY++, "✅ Ready to confirm spoils!", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            buffer.writeString(startX + 4, currentY++, "⚠️ Still need to remove more items", TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    /**
     * Renders information about the player's cargo holds.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @param player the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderCargoHoldsInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        Map<String, PlayerShipData> allPlayersData = gameSnapshot.getAllPlayersData();
        PlayerShipData playerData = allPlayersData.get(player.getNickname());

        if (playerData == null || playerData.getShipGrid() == null) {
            buffer.writeString(startX + 2, currentY++, "📦 Available Cargo Holds:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, "• No cargo holds available", TUIRenderer.COLOR_BRIGHT_BLACK);
            return currentY + 1;
        }

        buffer.writeString(startX + 2, currentY++, "📦 Available Cargo Holds:", TUIRenderer.COLOR_CYAN);

        ComponentData[][] shipGrid = playerData.getShipGrid();
        int cargoHoldIndex = 0;

        for (int i = 0; i < shipGrid.length && currentY < maxY - 3; i++) {
            for (int j = 0; j < shipGrid[i].length && currentY < maxY - 3; j++) {
                ComponentData component = shipGrid[i][j];
                if (component != null && "CargoHold".equals(component.getType())) {
                    String cargoInfo = String.format("• Hold %d at (%d,%d):", cargoHoldIndex, i, j);
                    buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);

                    String contents = formatCargoHoldContentsFromData(component);
                    buffer.writeString(startX + 6, currentY++, "Contents: " + contents, TUIRenderer.COLOR_BRIGHT_WHITE);

                    cargoHoldIndex++;
                    if (cargoHoldIndex > 0) currentY++;
                }
            }
        }

        if (cargoHoldIndex == 0) {
            buffer.writeString(startX + 4, currentY++, "• No cargo holds available", TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        return currentY + 1;
    }

    /**
     * Formats the contents of a cargo hold from its component data.
     *
     * @param component the {@link ComponentData} representing the cargo hold
     * @return a string describing the cargo hold's contents
     */
    private String formatCargoHoldContentsFromData(ComponentData component) {
        if (!(component instanceof CargoHoldData)) {
            return "Empty";
        }

        CargoHoldData cargoHoldData = (CargoHoldData) component;
        List<String> cargoColors = cargoHoldData.getCargoColors();

        if (cargoColors == null || cargoColors.isEmpty()) {
            return "Empty";
        }

        Map<String, Long> cargoCount = cargoColors.stream()
                .collect(Collectors.groupingBy(color -> color, Collectors.counting()));

        return cargoCount.entrySet().stream()
                .map(entry -> getColorNameFromString(entry.getKey()) + " x" + entry.getValue())
                .collect(Collectors.joining(", "));
    }

    /**
     * Converts a color string to a human-readable color name.
     *
     * @param colorString the color string
     * @return the color name as a string
     */
    private String getColorNameFromString(String colorString) {
        return switch (colorString.toLowerCase()) {
            case "red" -> "Red";
            case "green" -> "Green";
            case "blue" -> "Blue";
            case "yellow" -> "Yellow";
            case "white" -> "White";
            case "black" -> "Black";
            case "magenta" -> "Purple";
            case "cyan" -> "Cyan";
            case "orange" -> "Orange";
            case "pink" -> "Pink";
            default -> "Unknown";
        };
    }

    /**
     * Renders information about the player's batteries.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @param player the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderBatteriesInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 6) return currentY;

        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);

        buffer.writeString(startX + 2, currentY++, "🔋 Available Batteries:", TUIRenderer.COLOR_CYAN);

        if (batteries.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No batteries available", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < batteries.size() && currentY < maxY - 2; i++) {
                BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                Point pos = batteries.get(i).getValue();

                String batteryInfo = String.format("• Battery %d at (%d,%d): %d/%d units",
                        i, pos.x, pos.y, battery.getAvailability(), battery.getCapacity());
                String statusColor = battery.getAvailability() > 0 ? TUIRenderer.COLOR_WHITE : TUIRenderer.COLOR_BRIGHT_BLACK;
                buffer.writeString(startX + 4, currentY++, batteryInfo, statusColor);
            }
        }

        return currentY + 1;
    }

    /**
     * Renders information about recent actions taken during defeat management.
     *
     * @param buffer the TUI screen buffer to render to
     * @param startX the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY the maximum Y coordinate
     * @return the updated Y coordinate after rendering
     */
    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4) return currentY;

        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText = "";
            switch (lastAction) {
                case "removeCargo":
                    actionText = String.format("%s removed cargo as victory spoils", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "addCargo":
                    actionText = String.format("%s added cargo back to hold", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
                    break;
                case "removeBattery":
                    actionText = String.format("%s removed battery unit as spoils", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "addBattery":
                    actionText = String.format("%s restored battery unit", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
                    break;
                case "confirmSpoils":
                    actionText = String.format("%s completed spoils distribution", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    /**
     * Converts a {@link Color} object to a human-readable color name.
     *
     * @param color the color object
     * @return the color name as a string
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.BLACK)) return "Black";
        if (color.equals(Color.MAGENTA)) return "Purple";
        if (color.equals(Color.CYAN)) return "Cyan";
        if (color.equals(Color.ORANGE)) return "Orange";
        if (color.equals(Color.PINK)) return "Pink";
        return "Unknown";
    }

    /**
     * Returns a string describing the available commands for this state.
     *
     * @return a string listing available commands
     */
    public String renderAvailableCommands() {
        return """
                remove cargo <color> <row> <col>    - Remove cargo from hold
                add cargo <color> <row> <col>       - Add cargo to hold at (row, col)
                remove battery <row> <col>          - Remove battery unit as spoils
                choose battery <row> <col>          - User battery unit (select the same twice to restore)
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
        return "🎯 DEFEAT SMUGGLERS 🎯";
    }
}
