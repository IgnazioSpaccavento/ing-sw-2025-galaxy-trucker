package org.example.View.TUI.StateViews.CombatZone;

import java.awt.Point;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.example.Components.Cabine;
import org.example.Components.Component;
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
 * TUI view for the "Choose Astronaut" state in the Combat Zone (Zone 2 penalty).
 * <p>
 * This class is responsible for rendering the state where a penalized player must select astronauts for removal from their ship's cabins.
 * It displays the player's ship, enemy ships, ship details, available commands, astronaut selection progress, and relevant instructions.
 * </p>
 */
public class ChooseAstronautStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new ChooseAstronautStateTUIView with no initial game snapshot.
     */
    public ChooseAstronautStateTUIView() {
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
     * Renders the Choose Astronaut state to the provided TUI screen buffer.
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

        
        int infoCol = leftCol + 60;
        int infoY = startY + 1;

        
        infoY++;
        buffer.writeString(infoCol, infoY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(infoCol + 2, infoY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        infoY++;

        
        String statusMsg = getAstronautSelectionStatusMessage(player);
        if (!statusMsg.isEmpty()) {
            buffer.writeString(infoCol, infoY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            infoY++;
        }
        infoY = renderAstronautSelectionInfo(buffer, infoCol, infoY, maxY, player);

        
        AdventureCardData combatZoneCardData = gameSnapshot.getCombatZoneCard();
        int cardCol = infoCol + 90;
        int cardY = startY + 1;
        if (combatZoneCardData != null) {
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardArt = cardView.renderCardData(combatZoneCardData);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (String line : cardLines) {
                if (cardY >= maxY) break;
                buffer.writeString(cardCol, cardY++, line, TUIRenderer.COLOR_WHITE);
            }
        }
        
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, buffer.getWidth(), maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, buffer.getWidth(), maxY);
    }

    /**
     * Returns a status message about the astronaut selection process for the given player.
     *
     * @param player the player for whom the status message is generated
     * @return a string describing the current astronaut selection status
     */
    private String getAstronautSelectionStatusMessage(Player player) {
        if (gameSnapshot == null) {
            return "👨‍🚀 Astronaut selection in progress...";
        }

        try {
            if (isPlayerTurn(player)) {
                int remaining = getRemainingAstronautsToSelect();
                if (remaining > 0) {
                    return String.format("💀 ZONE 2 PENALTY: Select %d more astronaut(s) for removal!", remaining);
                } else {
                    return "✅ Ready to confirm astronaut removal!";
                }
            } else {
                String weakPlayerName = gameSnapshot.getAstronautWeakPlayer();
                if (weakPlayerName != null) {
                    return String.format("⏳ WAITING: %s is selecting astronauts for removal", weakPlayerName);
                } else {
                    return "⏳ WAITING: Another player is selecting astronauts for removal";
                }
            }
        } catch (Exception e) {
            return "👨‍🚀 Astronaut selection in progress...";
        }
    }

    /**
     * Renders information about the astronaut removal penalty and selection progress.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderAstronautSelectionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "👨‍🚀 Astronaut Removal Penalty:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        
        String weakPlayerName = gameSnapshot.getAstronautWeakPlayer();
        if (weakPlayerName != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Penalized Player: %s", weakPlayerName), TUIRenderer.COLOR_RED);
        }

        
        int required = getAstronautsToRemove();
        int selected = getAstronautsRemoved();
        String progressColor = selected >= required ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

        buffer.writeString(startX + 2, currentY++, String.format("Astronauts to remove: %d", required), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 2, currentY++, String.format("Progress: %d/%d selected", selected, required), progressColor);
        currentY++;

        
        if (isPlayerTurn(player)) {
            currentY = renderPlayerCabins(buffer, startX, currentY, maxY, player);
        }

        
        if (isPlayerTurn(player) && currentY < maxY - 3) {
            currentY = renderAstronautInstructions(buffer, startX, currentY, maxY);
        }

        return currentY;
    }

    /**
     * Renders the player's cabins and astronaut selection status for each cabin.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderPlayerCabins(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX + 2, currentY++, "🏠 Your Cabins and Astronauts:", TUIRenderer.COLOR_CYAN);

        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        Map<String, Integer> tempSelections = getPlayerTempSelections(player.getNickname());

        if (cabins.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cabins on your ship", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < cabins.size() && currentY < maxY - 3; i++) {
                Cabine cabin = (Cabine) cabins.get(i).getKey();
                Point position = cabins.get(i).getValue();

                int totalAstronauts = cabin.getNumAstronauts();
                String cabinKey = position.x + "," + position.y;
                int selectedForRemoval = tempSelections.getOrDefault(cabinKey, 0);
                int remaining = totalAstronauts - selectedForRemoval;

                String cabinInfo = String.format("Cabin %d at (%d,%d):", i + 1, position.x, position.y);
                buffer.writeString(startX + 4, currentY++, cabinInfo, TUIRenderer.COLOR_WHITE);

                String astronautInfo;
                String statusColor;
                if (selectedForRemoval > 0) {
                    astronautInfo = String.format("  Astronauts: %d total, %d selected for removal, %d remaining",
                            totalAstronauts, selectedForRemoval, remaining);
                    statusColor = TUIRenderer.COLOR_RED;
                } else {
                    astronautInfo = String.format("  Astronauts: %d total (none selected)", totalAstronauts);
                    statusColor = TUIRenderer.COLOR_BRIGHT_WHITE;
                }

                buffer.writeString(startX + 4, currentY++, astronautInfo, statusColor);

                
                if (totalAstronauts > 0) {
                    if (selectedForRemoval < totalAstronauts) {
                        buffer.writeString(startX + 6, currentY++, "→ Click to select astronaut for removal", TUIRenderer.COLOR_GREEN);
                    } else {
                        buffer.writeString(startX + 6, currentY++, "→ Click to deselect all astronauts", TUIRenderer.COLOR_YELLOW);
                    }
                } else {
                    buffer.writeString(startX + 6, currentY++, "→ No astronauts to remove", TUIRenderer.COLOR_BRIGHT_BLACK);
                }

                if (i < cabins.size() - 1) currentY++; 
            }
        }

        return currentY + 1;
    }

    /**
     * Renders instructions for selecting/deselecting astronauts and confirming removal.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @return the updated Y coordinate after rendering
     */
    private int renderAstronautInstructions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "📝 Instructions:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, "• Use 'choose cabin <cabin_index>' to select/deselect astronauts", TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, "• Click multiple times to select multiple astronauts from same cabin", TUIRenderer.COLOR_GREEN);

        if (canFinish()) {
            buffer.writeString(startX + 4, currentY++, "• Use 'ready' to confirm astronaut removal", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            int remaining = getRemainingAstronautsToSelect();
            buffer.writeString(startX + 4, currentY++, String.format("• Select %d more astronaut(s) before you can finish", remaining), TUIRenderer.COLOR_RED);
        }

        return currentY + 1;
    }

    

    /**
     * Checks if it is currently the given player's turn to select astronauts for removal.
     *
     * @param player the player to check
     * @return true if it is the player's turn, false otherwise
     */
    private boolean isPlayerTurn(Player player) {
        String weakPlayer = gameSnapshot.getAstronautWeakPlayer();
        return weakPlayer != null && weakPlayer.equals(player.getNickname());
    }

    /**
     * Gets the number of astronauts that must be removed according to the penalty.
     *
     * @return the number of astronauts to remove
     */
    private int getAstronautsToRemove() {
        return gameSnapshot.getAstronautsToRemove() != null ? gameSnapshot.getAstronautsToRemove() : 0;
    }

    /**
     * Gets the number of astronauts that have already been selected for removal.
     *
     * @return the number of astronauts already selected for removal
     */
    private int getAstronautsRemoved() {
        return gameSnapshot.getAstronautsRemoved() != null ? gameSnapshot.getAstronautsRemoved() : 0;
    }

    /**
     * Gets the number of astronauts still to be selected for removal.
     *
     * @return the number of remaining astronauts to select
     */
    private int getRemainingAstronautsToSelect() {
        return getAstronautsToRemove() - getAstronautsRemoved();
    }

    /**
     * Checks if the player can finish the astronaut removal process.
     *
     * @return true if the player can finish, false otherwise
     */
    private boolean canFinish() {
        return gameSnapshot.getCanFinishAstronautRemoval() != null ? gameSnapshot.getCanFinishAstronautRemoval() : false;
    }

    /**
     * Gets the temporary astronaut removal selections for the given player.
     *
     * @param playerNickname the nickname of the player
     * @return a map of cabin positions (as strings) to the number of astronauts selected for removal
     */
    private Map<String, Integer> getPlayerTempSelections(String playerNickname) {
        if (gameSnapshot.getTempAstronautSelections() != null) {
            return gameSnapshot.getTempAstronautSelections().getOrDefault(playerNickname, Collections.emptyMap());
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
                choose cabin <row> <col> - Select/deselect astronaut from cabin
                ready - Confirm astronaut removal (when enough selected)
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "👨‍🚀 CHOOSE ASTRONAUT - Zone 2 astronaut removal penalty! 👨‍🚀";
    }
}