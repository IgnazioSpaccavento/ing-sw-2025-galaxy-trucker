package org.example.View.TUI.StateViews;

import java.util.ArrayList;
import java.util.Map;

import org.example.AdventureCard.Smugglers;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class DeclareCannonPowerStateSmugglersTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStateSmugglersTUIView() {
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

        // right
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSmugglersCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }

        // Available commands
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        Double currentCannonPower = gameSnapshot.getCannonPower();
        String currentPlayerNick = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        String terminalPlayer = player.getNickname();
        if (currentPlayerNick != null && !player.getNickname().equals(currentPlayerNick)) {
            buffer.writeString(rightCol-5, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_BLUE);
            ry++;
            int enemyPower = gameSnapshot.getEnemyPower();
            int singlePower = player.getShip().getSingleEngineStrength();
            currentCannonPower += singlePower;
            buffer.writeString(rightCol+4, ry++, String.format("🎯 Cannon Power: (%.1f / %d)", currentCannonPower, enemyPower), TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(rightCol+4, ry++, String.format("🔋 Batteries needed: %d", gameSnapshot.getNeededBatteries()), TUIRenderer.COLOR_BRIGHT_CYAN);
        }
        else if (currentPlayerNick != null && currentPlayerNick.equals(terminalPlayer)){
            buffer.writeString(rightCol-5, ry++, "🎯 It's your turn!", TUIRenderer.COLOR_BRIGHT_GREEN);

            // Cannoni doppi disponibili (SUBITO DOPO 'It's your turn!')
            java.util.List<org.example.DataStructures.MutablePair<org.example.Components.Component, java.awt.Point>> cannons = player.getShip().getComponentType(org.example.Components.DoubleCannon.class);
            if (!cannons.isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, "Your double cannons:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < cannons.size(); i++) {
                    org.example.Components.DoubleCannon cannon = (org.example.Components.DoubleCannon) cannons.get(i).getKey();
                    java.awt.Point pos = cannons.get(i).getValue();
                    String direction;
                    if(cannon.getFront() == org.example.EnumerationType.ConnectionType.FUNCTION)
                        direction = "↑";
                    else if(cannon.getRight() == org.example.EnumerationType.ConnectionType.FUNCTION)
                        direction = "→";
                    else if(cannon.getBack() == org.example.EnumerationType.ConnectionType.FUNCTION)
                        direction = "↓";
                    else direction = "←";
                    String cannonInfo = String.format("  %d. Cannon at (%d,%d) - Power: %s", i, pos.x, pos.y, direction);
                    buffer.writeString(rightCol + 4, ry++, cannonInfo, TUIRenderer.COLOR_WHITE);
                }
            } else buffer.writeString(rightCol-5, ry++, "You don't have any double cannon...", TUIRenderer.COLOR_RED);
            ry++;

            // Batterie disponibili
            java.util.List<org.example.DataStructures.MutablePair<org.example.Components.Component, java.awt.Point>> batteries = player.getShip().getComponentType(org.example.Components.BatteryComponent.class);
            if (!batteries.isEmpty()) {
                buffer.writeString(rightCol-4, ry++, "Available batteries:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < batteries.size(); i++) {
                    org.example.Components.BatteryComponent battery = (org.example.Components.BatteryComponent) batteries.get(i).getKey();
                    java.awt.Point pos = batteries.get(i).getValue();
                    String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d", i, pos.x, pos.y, battery.getAvailability());
                    buffer.writeString(rightCol + 4, ry++, batteryInfo, TUIRenderer.COLOR_WHITE);
                }
            } else buffer.writeString(rightCol-4, ry++, "You ran out of battery...", TUIRenderer.COLOR_RED);
            ry++;

            // Poi info di stato battaglia
            int enemyPower = gameSnapshot.getEnemyPower();
            int singlePower = player.getShip().getSingleEngineStrength();
            currentCannonPower += singlePower;
            buffer.writeString(rightCol+4, ry++, String.format("🎯 Cannon Power: (%.1f / %.1f)", currentCannonPower, enemyPower), TUIRenderer.COLOR_BRIGHT_CYAN);
            buffer.writeString(rightCol+4, ry++, String.format("🔋 Batteries needed: %d", gameSnapshot.getNeededBatteries()), TUIRenderer.COLOR_BRIGHT_CYAN);
            ry++;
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

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSmugglersCard();
        if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
            Smugglers tempCard = new Smugglers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo().intValue() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                    new ArrayList<>(cardData.getCargo()),
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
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

    public String renderAvailableCommands() {
        return  """
                choose battery <row> <col>             - Select/deselect battery for cannon power
                declare double cannon <row> <col>      - Select/deselect double cannon
                ready                                  - Finish
                quit                                   - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SMUGGLERS CANNON POWER 🔫";
    }
}
