package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Pirates.DeclareCannonPowerState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;

public class DeclareCannonPowerStatePiratesTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStatePiratesTUIView(Game game) {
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

        // Colonna sinistra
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
                .collect(java.util.stream.Collectors.toList());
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

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        DeclareCannonPowerState cannonState = null;
        if (game != null && game.getCurrState() instanceof org.example.States.Pirates.DeclareCannonPowerState) {
            cannonState = (org.example.States.Pirates.DeclareCannonPowerState) game.getCurrState();
        }
        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        } else if (cannonState != null && cannonState.getCard() != null) {
            cardHeight = renderCardFromState(buffer, rightCol, ry, maxY, cannonState);
            ry += cardHeight;
        }

        // Comandi disponibili
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Turn indicator
        if (cannonState != null) {
            Player currentPlayer = cannonState.getCurrentPlayerObject();
            if (currentPlayer != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + currentPlayer.getNickname() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        }

        if (cannonState != null) {
            String status = getCannonPowerStatusMessage(cannonState, player);
            if (!status.isEmpty()) {
                buffer.writeString(rightCol, ry++, status, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            // Mostra dettagli SOLO se è il turno del giocatore
            Player currentPlayer = cannonState.getCurrentPlayerObject();
            if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname())) {
                ry = renderCannonPowerDetails(buffer, rightCol, ry, maxY, cannonState, player);
            }
        } else if (gameSnapshot != null) {
            try {
                Pirates piratesCard = null;
                AdventureCardData cardData = null;
                if (gameSnapshot.getPiratesCard() != null) {
                    cardData = gameSnapshot.getPiratesCard();
                    piratesCard = new Pirates(
                            cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                            cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                            new ArrayList<>(),
                            cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                            cardData.getId(),
                            cardData.getLevel()
                    );
                }
                int currentPlayerIndex = 0;
                if (gameSnapshot.getLastActionPlayer() != null) {
                    for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                        String playerName = gameSnapshot.getRanking().get(i).getKey().getNickname();
                        if (playerName.equals(gameSnapshot.getLastActionPlayer())) {
                            currentPlayerIndex = i;
                            break;
                        }
                    }
                }
                Double currentCannonPower = null;
                if (cardData != null && cardData.getCardSpecificData() != null && cardData.getCardSpecificData().get("currentCannonPower") != null) {
                    Object val = cardData.getCardSpecificData().get("currentCannonPower");
                    if (val instanceof Number) {
                        currentCannonPower = ((Number) val).doubleValue();
                    }
                }
                org.example.States.Pirates.DeclareCannonPowerState tempState = new org.example.States.Pirates.DeclareCannonPowerState(game, piratesCard, currentPlayerIndex, piratesCard != null ? piratesCard.getCannonStrength() : 0);
                String statusMsg;
                Player currentPlayer = tempState.getCurrentPlayerObject();
                boolean isMyTurn = currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname());
                if (currentCannonPower != null) {
                    statusMsg = String.format("🎯 CURRENT CANNON POWER: %.1f", currentCannonPower);
                    buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                    ry++;
                } else {
                    statusMsg = getCannonPowerStatusMessage(tempState, player);
                    if (!statusMsg.isEmpty()) {
                        buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                        ry++;
                    }
                }
                // Mostra dettagli SOLO se è il turno del giocatore
                if (isMyTurn) {
                    ry = renderCannonPowerDetailsWithOverride(buffer, rightCol, ry, maxY, tempState, player, currentCannonPower);
                }
            } catch (Exception e) {
                buffer.writeString(rightCol, ry++, "Error creating temporary state", TUIRenderer.COLOR_RED);
                ry++;
            }
        }
    }

    private String getCannonPowerStatusMessage(DeclareCannonPowerState cannonState, Player player) {
        Player currentPlayer = cannonState.getCurrentPlayerObject();
        if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname())) {
            double currentPower = gameSnapshot.getCannonPower();
            double enemyPower = cannonState.getCannonPowerEnemy();
            return String.format("🎯 YOUR TURN: Select cannons and batteries! Current power: %.1f vs Enemy: %d",
                    currentPower, enemyPower);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to declare cannon power...";
        }
        return "⏳ Waiting for player to declare cannon power...";
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPiratesCard();
        if (cardData != null && "Pirates".equals(cardData.getCardType())) {
            Pirates tempCard = new Pirates(
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                    cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                    new ArrayList<>(),
                    cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            PiratesTUIView cardView = new PiratesTUIView();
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

    private int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, DeclareCannonPowerState state) {
        Pirates card = state.getCard();
        if (card != null) {
            PiratesTUIView cardView = new PiratesTUIView();
            String cardArt = cardView.renderCard(card);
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

    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                         DeclareCannonPowerState cannonState, Player player) {
        buffer.writeString(startX, currentY++, "🔫 Cannon Power Configuration:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        List<MutablePair<Component, Point>> cannons = player.getShip().getComponentType(DoubleCannon.class);
        if (!cannons.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Double Cannons:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < cannons.size() && currentY < maxY; i++) {
                DoubleCannon cannon = (DoubleCannon) cannons.get(i).getKey();
                Point pos = cannons.get(i).getValue();
                String cannonInfo = String.format("  %d. Cannon at (%d,%d) - Power: %s",
                        i, pos.x, pos.y, cannon.getFront() == org.example.EnumerationType.ConnectionType.FUNCTION ? "2" : "1");
                buffer.writeString(startX + 4, currentY++, cannonInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No double cannons available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        if (!batteries.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Batteries:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < batteries.size() && currentY < maxY; i++) {
                BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                Point pos = batteries.get(i).getValue();
                String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d",
                        i, pos.x, pos.y, battery.getAvailability());
                buffer.writeString(startX + 4, currentY++, batteryInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No batteries available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        double currentPower = cannonState.getCannonPower();
        double enemyPower = cannonState.getCannonPowerEnemy();
        buffer.writeString(startX + 2, currentY++, String.format("Current Cannon Power: %.1f", currentPower), TUIRenderer.COLOR_BRIGHT_GREEN);
        buffer.writeString(startX + 2, currentY++, String.format("Enemy Cannon Power: %d", enemyPower), TUIRenderer.COLOR_BRIGHT_RED);

        double singleCannonPower = player.getShip().getSingleCannonStrength();
        if (singleCannonPower > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Single Cannons Power: %.0f", singleCannonPower), TUIRenderer.COLOR_GREEN);
        }

        int purpleAlien = player.getShip().getPurpleAlien();
        if (purpleAlien > 0 && currentPower > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Purple Alien Bonus: +%d", purpleAlien), TUIRenderer.COLOR_PURPLE);
        }

        List<DoubleCannon> selectedCannons = cannonState.getCannons();
        List<MutablePair<BatteryComponent, Integer>> selectedBatteries = cannonState.getBatteries();

        if (!selectedCannons.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Selected Cannons: " + selectedCannons.size(), TUIRenderer.COLOR_YELLOW);
        }
        if (!selectedBatteries.isEmpty()) {
            int totalBatteries = selectedBatteries.stream().mapToInt(MutablePair::getValue).sum();
            buffer.writeString(startX + 2, currentY++, "Selected Batteries: " + totalBatteries, TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    private int renderCannonPowerDetailsWithOverride(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DeclareCannonPowerState cannonState, Player player, Double overridePower) {
        buffer.writeString(startX, currentY++, "🔫 Cannon Power Configuration:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        List<MutablePair<Component, Point>> cannons = player.getShip().getComponentType(DoubleCannon.class);
        if (!cannons.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Double Cannons:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < cannons.size() && currentY < maxY; i++) {
                DoubleCannon cannon = (DoubleCannon) cannons.get(i).getKey();
                Point pos = cannons.get(i).getValue();
                String cannonInfo = String.format("  %d. Cannon at (%d,%d) - Power: %s",
                        i, pos.x, pos.y, cannon.getFront() == org.example.EnumerationType.ConnectionType.FUNCTION ? "2" : "1");
                buffer.writeString(startX + 4, currentY++, cannonInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No double cannons available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Informazioni sulle batterie disponibili
        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        if (!batteries.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Batteries:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < batteries.size() && currentY < maxY; i++) {
                BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                Point pos = batteries.get(i).getValue();
                String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d",
                        i, pos.x, pos.y, battery.getAvailability());
                buffer.writeString(startX + 4, currentY++, batteryInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No batteries available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Informazioni sul potere attuale
        double currentPower = overridePower != null ? overridePower : cannonState.getCannonPower();
        buffer.writeString(startX + 2, currentY++, String.format("Current Cannon Power: %.1f", currentPower), TUIRenderer.COLOR_BRIGHT_GREEN);

        // Potere dei cannoni singoli
        double singleCannonPower = player.getShip().getSingleCannonStrength();
        if (singleCannonPower > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Single Cannons Power: %.0f", singleCannonPower), TUIRenderer.COLOR_GREEN);
        }

        // Bonus alieno viola
        int purpleAlien = player.getShip().getPurpleAlien();
        if (purpleAlien > 0 && currentPower > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Purple Alien Bonus: +%d", purpleAlien), TUIRenderer.COLOR_PURPLE);
        }

        return currentY + 1;
    }

    @Override
    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose battery <battery_index> - Select/deselect battery
                declare double cannon <cannon_index> - Select/deselect cannon
                ready - Confirm cannon power declaration
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 PIRATES CANNON POWER - Declare your strength! 🔫";
    }
}
