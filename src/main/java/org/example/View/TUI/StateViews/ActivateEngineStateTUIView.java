package org.example.View.TUI.StateViews;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.OpenSpace.ActivateEngineState;
import org.example.States.Pirates.SmallCannonFireState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.OpenSpaceTUIView;
import org.example.AdventureCard.OpenSpace;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class ActivateEngineStateTUIView implements StateTUIView {
    private String feedbackMessage = "";
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public ActivateEngineStateTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public ActivateEngineStateTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = currentY;

        ActivateEngineState engineState = null;
        if (game != null && game.getCurrState() instanceof ActivateEngineState) {
            engineState = (ActivateEngineState) game.getCurrState();
        }
        if (gameSnapshot != null && gameSnapshot.getOpenSpaceCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        } else if (engineState != null && engineState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, engineState);
            ry += 12;
        }
        if (engineState != null) {
            ry = renderEngineActivationInfo(buffer, rightCol, ry, maxY, engineState, player);
        }

        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        if (engineState != null) {
            String statusMsg = getStatusMessage(engineState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            }
            ry++;

            ry = renderEngineActivationInfo(buffer, rightCol, ry, maxY, engineState, player);
        }
    }

    private String getStatusMessage(ActivateEngineState engineState, Player player) {
        if (engineState.isPlayerReady(player)) {
            int readyCount = engineState.getReady().size();
            int totalPlayers = game.getNumPlayers();
            return "✅ You are ready! Waiting for other players... (" + readyCount + "/" + totalPlayers + ")";
        }

        int playerPower = engineState.getPlayerPower(player);
        return "🚂 Configure your engines! Current power: " + playerPower;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getOpenSpaceCard();
        if (cardData != null && "OpenSpace".equals(cardData.getCardType())) {
            OpenSpace tempCard = new OpenSpace(cardData.getId(), cardData.getLevel());
            OpenSpaceTUIView cardView = new OpenSpaceTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < Math.min(cardLines.length, 10) && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, ActivateEngineState state) {
        OpenSpace card = state.getCard();
        if (card != null) {
            OpenSpaceTUIView cardView = new OpenSpaceTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < Math.min(cardLines.length, 10) && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
    }

    private int renderEngineActivationInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                           ActivateEngineState state, Player player) {
        if (currentY >= maxY - 20) return currentY;

        buffer.writeString(startX, currentY++, "🚂 Engine Activation:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Potere totale del giocatore
        int playerPower = state.getPlayerPower(player);
        buffer.writeString(startX + 2, currentY++, "Total Engine Power: " + playerPower, TUIRenderer.COLOR_BRIGHT_GREEN);
        currentY++;

        // Potere base dai motori singoli
        int singleEnginePower = player.getShip().getSingleEngineStrength();
        if (singleEnginePower > 0) {
            buffer.writeString(startX + 2, currentY++, "Single Engines Power: " + singleEnginePower, TUIRenderer.COLOR_GREEN);
        }

        // Bonus alieno marrone
        int brownAlien = player.getShip().getBrownAlien();
        if (brownAlien > 0 && playerPower > 0) {
            buffer.writeString(startX + 2, currentY++, "Brown Alien Bonus: +" + brownAlien, TUIRenderer.COLOR_YELLOW);
        }
        currentY++;

        if (!state.isPlayerReady(player)) {
            List<MutablePair<Component, Point>> doubleEngines = player.getShip().getComponentType(DoubleEngine.class);
            if (!doubleEngines.isEmpty()) {
                buffer.writeString(startX + 2, currentY++, "Available Double Engines:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < doubleEngines.size() && currentY < maxY; i++) {
                    DoubleEngine engine = (DoubleEngine) doubleEngines.get(i).getKey();
                    Point pos = doubleEngines.get(i).getValue();
                    String engineInfo = String.format("  %d. Engine at (%d,%d) - Power: +2", i, pos.x, pos.y);
                    buffer.writeString(startX + 4, currentY++, engineInfo, TUIRenderer.COLOR_WHITE);
                }
            } else {
                buffer.writeString(startX + 2, currentY++, "No double engines available", TUIRenderer.COLOR_RED);
            }
            currentY++;

            // Batterie disponibili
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

            // Selezioni correnti
            List<DoubleEngine> selectedEngines = state.getPlayerEngines(player);
            List<MutablePair<BatteryComponent, Integer>> selectedBatteries = state.getPlayerBatteries(player);

            if (!selectedEngines.isEmpty()) {
                buffer.writeString(startX + 2, currentY++, "Selected Engines: " + selectedEngines.size(), TUIRenderer.COLOR_YELLOW);
            }
            if (!selectedBatteries.isEmpty()) {
                int totalBatteries = selectedBatteries.stream().mapToInt(MutablePair::getValue).sum();
                buffer.writeString(startX + 2, currentY++, "Selected Batteries: " + totalBatteries, TUIRenderer.COLOR_YELLOW);
            }

            if (!selectedEngines.isEmpty() || !selectedBatteries.isEmpty()) {
                int batteryCount = selectedBatteries.stream().mapToInt(MutablePair::getValue).sum();
                int engineCount = selectedEngines.size();
                if (batteryCount == engineCount) {
                    buffer.writeString(startX + 2, currentY++, "✅ Ready to activate engines!", TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    buffer.writeString(startX + 2, currentY++,
                            "⚠️ Need equal batteries and engines (" + batteryCount + " vs " + engineCount + ")",
                            TUIRenderer.COLOR_BRIGHT_RED);
                }
            }
            currentY++;
        }

        List<Player> readyPlayers = state.getReady();
        if (!readyPlayers.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Ready Players:", TUIRenderer.COLOR_CYAN);
            for (Player readyPlayer : readyPlayers) {
                int power = state.getPlayerPower(readyPlayer);
                String powerInfo = String.format("  ✅ %s - Power: %d", readyPlayer.getNickname(), power);
                buffer.writeString(startX + 4, currentY++, powerInfo, TUIRenderer.COLOR_GREEN);
            }
        }

        return currentY + 1;
    }


    public String renderAvailableCommands() {
        return """
                quit                                                      - Exit the game
                choose double engine <row> <col> + battery <row> <col>    - Choose a double engine and the battery component
                deselect double engine <row> <col> + battery <row> <col>  - Deselect the double engine that you have chosen
                ready                                                     - Activate engines and go straight on
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚂 ACTIVATE ENGINE - Power up your ship! 🚂";
    }

}
