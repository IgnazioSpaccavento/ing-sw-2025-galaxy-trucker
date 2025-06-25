package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.AdventureCard.Smugglers;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class DefeatSmugglersStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private Smugglers card;

    public DefeatSmugglersStateTUIView() {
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

        // Left column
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Right column
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        // Smugglers card
        if (gameSnapshot != null && gameSnapshot.getSmugglersCard() != null) {
            this.card = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }

        // Available commands
        ry += 5;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Enhanced state information
        if (gameSnapshot != null) {
            ry = renderDefeatStatusMessage(buffer, rightCol, ry, maxY, player);
            ry = renderVictorySpoilsInfo(buffer, rightCol, ry, maxY, player);
            ry = renderRecentActions(buffer, rightCol, ry, maxY);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        StringBuilder sb = new StringBuilder();
        sb.append("  Color: ").append(playerData.getPlayerColor()).append("\n");
        sb.append("  Credit: ").append(playerData.getCredit()).append("\n");
        sb.append("  Astronauts: ").append(playerData.getNumAstronaut()).append("\n");
        sb.append("  Connectors: ").append(playerData.getExposedConnectors());
        return sb.toString();
    }

    private Smugglers renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getSmugglersCard();
        Smugglers tempCard = null;

        if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
            tempCard = new Smugglers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCargos() != null ? cardData.getCargos() : new ArrayList<>(),
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );

            SmugglersTUIView cardView = new SmugglersTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
    }

    private int renderDefeatStatusMessage(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null) {
            if (currentPlayer.getNickname().equals(player.getNickname())) {
                buffer.writeString(startX, currentY++, "🎯 YOUR TURN: Manage victory spoils!", TUIRenderer.COLOR_BRIGHT_GREEN);
                buffer.writeString(startX + 2, currentY++, "Victory over the smugglers brings rewards!", TUIRenderer.COLOR_BRIGHT_CYAN);
            } else {
                buffer.writeString(startX, currentY++, String.format("⏳ %s is managing spoils...", currentPlayer.getNickname()), TUIRenderer.COLOR_YELLOW);
                buffer.writeString(startX + 2, currentY++, "Wait for your turn to collect rewards", TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    private int renderVictorySpoilsInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname())) {
            buffer.writeString(startX, currentY++, "🎁 Victory Spoils Management:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            currentY++;

            // Show spoils progress from GameStateSnapshot
            currentY = renderSpoilsProgress(buffer, startX, currentY, maxY);

            // Show cargo holds with their contents
            currentY = renderCargoHoldsInfo(buffer, startX, currentY, maxY, player);

            // Show battery components
            currentY = renderBatteriesInfo(buffer, startX, currentY, maxY, player);

            // Instructions
            buffer.writeString(startX, currentY++, "📝 Instructions:", TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(startX + 2, currentY++, "• Remove required cargo and batteries as spoils", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 2, currentY++, "• Use 'add' commands to restore items if needed", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 2, currentY++, "• Use 'ready' when finished managing spoils", TUIRenderer.COLOR_GREEN);
        } else {
            buffer.writeString(startX, currentY++, "🎁 Awaiting spoils distribution...", TUIRenderer.COLOR_BRIGHT_PURPLE);
            if (currentPlayer != null) {
                buffer.writeString(startX + 2, currentY++, String.format("%s is collecting victory rewards", currentPlayer.getNickname()), TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    private int renderSpoilsProgress(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 8) return currentY;

        // Use GameStateSnapshot data for persistent information
        List<Color> cargoToRemove = gameSnapshot.getCargoToRemove();
        List<Color> removedCargos = gameSnapshot.getRemovedCargos();
        int batteriesToRemove = gameSnapshot.getBatteriesToRemove();
        int removedBatteries = gameSnapshot.getRemovedBatteries();

        buffer.writeString(startX + 2, currentY++, "📊 Spoils Progress:", TUIRenderer.COLOR_BRIGHT_CYAN);

        // Cargo progress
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

        // Battery progress
        buffer.writeString(startX + 4, currentY++, String.format("Batteries to remove: %d", batteriesToRemove),
                batteriesToRemove > 0 ? TUIRenderer.COLOR_RED : TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, String.format("Batteries removed: %d", removedBatteries), TUIRenderer.COLOR_WHITE);

        // Ready status
        boolean canFinish = (cargoToRemove == null || cargoToRemove.isEmpty()) && batteriesToRemove == 0;
        if (canFinish) {
            buffer.writeString(startX + 4, currentY++, "✅ Ready to confirm spoils!", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            buffer.writeString(startX + 4, currentY++, "⚠️ Still need to remove more items", TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    private int renderCargoHoldsInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);

        buffer.writeString(startX + 2, currentY++, "📦 Available Cargo Holds:", TUIRenderer.COLOR_CYAN);

        if (cargoHolds.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cargo holds available", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < cargoHolds.size() && currentY < maxY - 3; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point pos = cargoHolds.get(i).getValue();

                String cargoInfo = String.format("• Hold %d at (%d,%d):", i, pos.x, pos.y);
                buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);

                String contents = formatCargoHoldContents(cargoHold);
                buffer.writeString(startX + 6, currentY++, "Contents: " + contents, TUIRenderer.COLOR_BRIGHT_WHITE);

                if (i < cargoHolds.size() - 1) currentY++;
            }
        }

        return currentY + 1;
    }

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

    private String formatCargoHoldContents(CargoHold cargoHold) {
        if (cargoHold.getCargo().isEmpty()) {
            return "Empty";
        }

        Map<Color, Long> cargoCount = cargoHold.getCargo().stream()
                .collect(Collectors.groupingBy(color -> color, Collectors.counting()));

        return cargoCount.entrySet().stream()
                .map(entry -> getColorName(entry.getKey()) + " x" + entry.getValue())
                .collect(Collectors.joining(", "));
    }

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

    @Override
    public String getStateTitle() {
        return "🎯 DEFEAT SMUGGLERS 🎯";
    }
}