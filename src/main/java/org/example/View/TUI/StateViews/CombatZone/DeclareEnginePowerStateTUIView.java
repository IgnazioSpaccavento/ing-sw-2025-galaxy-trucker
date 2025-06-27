package org.example.View.TUI.StateViews.CombatZone;

import java.awt.Point;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for the "Declare Engine Power" state in the Combat Zone.
 * <p>
 * This class is responsible for rendering the state where players declare their engine power and select batteries/engines for combat.
 * It displays the player's ship, enemy ships, ship details, available commands, engine power status, and relevant instructions.
 * </p>
 */
public class DeclareEnginePowerStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new DeclareEnginePowerStateTUIView with no initial game snapshot.
     */
    public DeclareEnginePowerStateTUIView() {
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
     * Renders the Declare Engine Power state to the provided TUI screen buffer.
     *
     * @param buffer   the {@link TUIScreenBuffer} to render to
     * @param player   the current {@link Player} viewing the state
     * @param startY   the starting Y coordinate for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY + 1, "Waiting for game data...", TUIRenderer.COLOR_WHITE);
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        
        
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
        if (gameSnapshot.getOtherPlayersShips() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getOtherPlayersShips().entrySet()) {
                if (y >= maxY) break;
                String enemyNickname = entry.getKey();
                PlayerShipData enemyShipData = entry.getValue();
                buffer.writeString(leftCol, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                String[] enemyShipArt = renderCompactEnemyShipFromData(enemyShipData).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                }
                y++;
            }
        }
        
        
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        
        int infoCol = leftCol + 70;
        int infoY = startY + 1;

        
        buffer.writeString(infoCol, infoY++, String.format("Current Zone: %d", gameSnapshot.getCurrentZone()), TUIRenderer.COLOR_BRIGHT_CYAN);
        if (gameSnapshot.getReadyPlayers() != null && !gameSnapshot.getReadyPlayers().isEmpty()) {
            buffer.writeString(infoCol, infoY++, "Ready Players:", TUIRenderer.COLOR_BRIGHT_GREEN);
            for (String nick : gameSnapshot.getReadyPlayers()) {
                buffer.writeString(infoCol + 2, infoY++, nick, TUIRenderer.COLOR_GREEN);
            }
        }
        if (gameSnapshot.getPlayerEnginePowers() != null && !gameSnapshot.getPlayerEnginePowers().isEmpty()) {
            buffer.writeString(infoCol, infoY++, "Engine Power per Player:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            for (Map.Entry<String, Double> entry : gameSnapshot.getPlayerEnginePowers().entrySet()) {
                buffer.writeString(infoCol + 2, infoY++, entry.getKey() + ": " + entry.getValue(), TUIRenderer.COLOR_YELLOW);
            }
        }
        infoY++;

        
        infoY++;
        buffer.writeString(infoCol, infoY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(infoCol + 2, infoY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        infoY++;

        
        String statusMsg = getEngineDeclarationStatusMessage(player);
        if (!statusMsg.isEmpty()) {
            buffer.writeString(infoCol, infoY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            infoY++;
        }
        renderEngineDeclarationInfo(buffer, infoCol, infoY, maxY, player);
        
        
        AdventureCardData combatZoneCardData = gameSnapshot.getCombatZoneCard();
        int cardCol = infoCol + 100;
        int cardY = startY + 1;
        if (combatZoneCardData != null) {
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardArt = cardView.renderCardData(combatZoneCardData);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (String line : cardLines) {
                if(cardY >= maxY) break;
                buffer.writeString(cardCol, cardY++, line, TUIRenderer.COLOR_WHITE);
            }
        }

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, buffer.getWidth(), maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, buffer.getWidth(), maxY);
    }

    /**
     * Returns a status message about the engine declaration process for the given player.
     *
     * @param player the player for whom the status message is generated
     * @return a string describing the current engine declaration status
     */
    private String getEngineDeclarationStatusMessage(Player player) {
        if (isPlayerReady(player.getNickname())) {
            return "✅ YOU ARE READY! Waiting for other players...";
        } else {
            return "⚡ YOUR TURN: Declare your engine configuration!";
        }
    }

    /**
     * Renders information about the engine declaration phase, including player and other players' status.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     */
    private void renderEngineDeclarationInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return;

        buffer.writeString(startX, currentY++, "⚡ Engine Power Preparation:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        int totalPlayers = gameSnapshot.getAllPlayersData() != null ? gameSnapshot.getAllPlayersData().size() : 0;
        int readyPlayers = gameSnapshot.getReadyPlayers() != null ? gameSnapshot.getReadyPlayers().size() : 0;

        buffer.writeString(startX + 2, currentY++, "📋 Engine Power Phase Info:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, String.format("Ready Players: %d/%d", readyPlayers, totalPlayers), TUIRenderer.COLOR_WHITE);
        currentY++;

        
        currentY = renderPlayerEngineStatus(buffer, startX, currentY, maxY, player);

        
        if (!isPlayerReady(player.getNickname()) && currentY < maxY - 8) {
            currentY = renderAvailableEngineComponents(buffer, startX, currentY, maxY, player);
        }

        
        if (currentY < maxY - 5) {
            renderOtherPlayersEngineStatus(buffer, startX, currentY, maxY, player);
        }
    }

    /**
     * Renders the current player's engine configuration and selected components.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderPlayerEngineStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "⚡ Your Engine Configuration:", TUIRenderer.COLOR_CYAN);

        double currentPower = getPlayerPower(player.getNickname());
        String powerColor = currentPower > 0 ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
        buffer.writeString(startX + 4, currentY++, String.format("Current Power: %.0f", currentPower), powerColor);

        List<String> selectedEngines = getPlayerEngines(player.getNickname());
        buffer.writeString(startX + 4, currentY++, String.format("Selected Double Engines: %d", selectedEngines.size()), TUIRenderer.COLOR_WHITE);
        for (String engineInfo : selectedEngines) {
            if (currentY >= maxY - 3) break;
            buffer.writeString(startX + 6, currentY++, String.format("• %s (+2 power)", engineInfo), TUIRenderer.COLOR_GREEN);
        }

        Map<String, Integer> selectedBatteries = getPlayerBatteries(player.getNickname());
        int totalBatteries = selectedBatteries.values().stream().mapToInt(Integer::intValue).sum();
        buffer.writeString(startX + 4, currentY++, String.format("Selected Batteries: %d (Total: %d)", selectedBatteries.size(), totalBatteries), TUIRenderer.COLOR_WHITE);
        for (Map.Entry<String, Integer> entry : selectedBatteries.entrySet()) {
            if (currentY >= maxY - 3) break;
            buffer.writeString(startX + 6, currentY++, String.format("• %s: %d used", entry.getKey(), entry.getValue()), TUIRenderer.COLOR_YELLOW);
        }

        if (!isPlayerReady(player.getNickname())) {
            boolean balanced = selectedEngines.size() == totalBatteries;
            String balanceMsg = balanced ? "✅ Engines and batteries balanced" : "❌ Need equal engines and batteries";
            String balanceColor = balanced ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, balanceMsg, balanceColor);
        } else {
            buffer.writeString(startX + 4, currentY++, "✅ Configuration locked in!", TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        return currentY + 1;
    }

    /**
     * Renders the available double engines and battery components for the player to select.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderAvailableEngineComponents(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "⚙️ Available Components:", TUIRenderer.COLOR_CYAN);

        List<MutablePair<Component, Point>> doubleEngines = player.getShip().getComponentType(DoubleEngine.class);
        if (!doubleEngines.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Double Engines:", TUIRenderer.COLOR_WHITE);
            for (MutablePair<Component, Point> enginePair : doubleEngines) {
                if (currentY >= maxY - 3) break;
                buffer.writeString(startX + 6, currentY++, String.format("• %s at (%d,%d) (+2 power)",
                        enginePair.getKey().getClass().getSimpleName(), enginePair.getValue().x, enginePair.getValue().y), TUIRenderer.COLOR_GREEN);
            }
        } else {
            buffer.writeString(startX + 4, currentY++, "• No Double Engines available", TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        if (!batteries.isEmpty() && currentY < maxY - 3) {
            buffer.writeString(startX + 4, currentY++, "Battery Components:", TUIRenderer.COLOR_WHITE);
            for (MutablePair<Component, Point> batteryPair : batteries) {
                if (currentY >= maxY - 2) break;
                BatteryComponent battery = (BatteryComponent) batteryPair.getKey();
                Point pos = batteryPair.getValue();
                buffer.writeString(startX + 6, currentY++, String.format("• %s at (%d,%d) - %d available",
                        battery.getClass().getSimpleName(), pos.x, pos.y, battery.getAvailability()), TUIRenderer.COLOR_YELLOW);
            }
        }

        return currentY + 1;
    }

    /**
     * Renders the engine status of other players in the game.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param currentPlayer the current player (to exclude from the list)
     * @return the updated Y coordinate after rendering
     */
    private int renderOtherPlayersEngineStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player currentPlayer) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "👥 Other Players:", TUIRenderer.COLOR_CYAN);

        if (gameSnapshot.getAllPlayersData() == null) return currentY;

        for (String playerNick : gameSnapshot.getAllPlayersData().keySet()) {
            if (playerNick.equals(currentPlayer.getNickname())) continue;
            if (currentY >= maxY - 2) break;

            boolean isReady = isPlayerReady(playerNick);
            double power = getPlayerPower(playerNick);

            String statusIcon = isReady ? "✅" : "⏳";
            String statusColor = isReady ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

            buffer.writeString(startX + 4, currentY++, String.format("%s %s - Power: %.0f %s",
                    statusIcon, playerNick, power, isReady ? "(Ready)" : "(Preparing)"), statusColor);
        }

        return currentY + 1;
    }
    
    
    
    /**
     * Checks if the specified player is ready (has locked in their engine configuration).
     *
     * @param nickname the nickname of the player
     * @return true if the player is ready, false otherwise
     */
    private boolean isPlayerReady(String nickname) {
        return gameSnapshot != null && gameSnapshot.getReadyPlayers() != null && gameSnapshot.getReadyPlayers().contains(nickname);
    }
    
    /**
     * Gets the declared engine power for the specified player.
     *
     * @param nickname the nickname of the player
     * @return the declared engine power for the player
     */
    private double getPlayerPower(String nickname) {
        if (gameSnapshot != null && gameSnapshot.getPlayerEnginePowers() != null) {
            return gameSnapshot.getPlayerEnginePowers().getOrDefault(nickname, 0.0);
        }
        return 0.0;
    }

    /**
     * Gets the list of selected double engines for the specified player.
     *
     * @param nickname the nickname of the player
     * @return a list of strings describing the selected double engines
     */
    private List<String> getPlayerEngines(String nickname) {
        if (gameSnapshot != null && gameSnapshot.getPlayerSelectedEngines() != null) {
            return gameSnapshot.getPlayerSelectedEngines().getOrDefault(nickname, Collections.emptyList());
        }
        return Collections.emptyList();
    }
    
    /**
     * Gets the selected batteries for the specified player.
     *
     * @param nickname the nickname of the player
     * @return a map of battery positions (as strings) to the number of batteries selected
     */
    private Map<String, Integer> getPlayerBatteries(String nickname) {
        if (gameSnapshot != null && gameSnapshot.getPlayerSelectedBatteries() != null) {
            return gameSnapshot.getPlayerSelectedBatteries().getOrDefault(nickname, Collections.emptyMap());
        }
        return Collections.emptyMap();
    }

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param shipData the data of the enemy ship
     * @return a string representing the compact summary of the enemy ship
     */
    private String renderCompactEnemyShipFromData(PlayerShipData shipData) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  Credits: %d, Astronauts: %d\n", shipData.getCredit(), shipData.getNumAstronaut()));
        sb.append(String.format("  Exposed Connectors: %d", shipData.getExposedConnectors()));
        return sb.toString();
    }
    
    /**
     * Returns a string describing the available commands for this state.
     *
     * @return a string listing available commands
     */
    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose battery <row> <col> - Select/deselect battery for engine
                choose double engine <row> <col> - Select/deselect double engine
                ready - Lock in your engine configuration
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "⚡ DECLARE ENGINE POWER - Set your power for combat zones! ⚡";
    }
}
