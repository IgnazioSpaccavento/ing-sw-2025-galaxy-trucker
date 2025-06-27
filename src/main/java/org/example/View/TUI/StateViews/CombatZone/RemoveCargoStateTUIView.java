package org.example.View.TUI.StateViews.CombatZone;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.States.CombatZone.ZoneTwo.RemoveCargoState;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for the "Remove Cargo" state in the Combat Zone.
 * <p>
 * This class is responsible for rendering the state where a penalized player must remove cargo and batteries from their ship as a penalty.
 * It displays the player's ship, enemy ships, ship details, cargo/battery requirements, current resources, and available commands.
 * </p>
 */
public class RemoveCargoStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new RemoveCargoStateTUIView with no initial game snapshot.
     */
    public RemoveCargoStateTUIView() {
        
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
     * Renders the Remove Cargo state to the provided TUI screen buffer.
     *
     * @param buffer   the {@link TUIScreenBuffer} to render to
     * @param player   the current {@link Player} viewing the state
     * @param startY   the starting Y coordinate for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per RemoveCargoStateTUIView");
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        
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
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();
                
                
                if (nickname.equals(player.getNickname())) {
                    continue;
                }
                
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, leftCol, y, maxY, nickname, playerData);
                y += 4; 
            }
        }

        
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        
        CombatZone combatZoneCard = null;
        RemoveCargoState cargoState = null;
        if(gameSnapshot.getCombatZoneCard() != null) {
            combatZoneCard = renderCardFromSnapshot();
        }
        int cardCol = leftCol + 30; 
        int cardY = startY + 1;
        if (combatZoneCard != null) {
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardArt = cardView.renderCard(combatZoneCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (String line : cardLines) {
                if(cardY >= maxY) break;
                buffer.writeString(cardCol, cardY++, line, TUIRenderer.COLOR_BRIGHT_RED);
            }
        }

        
        int infoCol = cardCol + 32;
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

        
        String statusMsg = getCargoRemovalStatusMessage(player);
        if (!statusMsg.isEmpty()) {
            buffer.writeString(infoCol, infoY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            infoY++;
        }
        infoY = renderCargoRemovalInfo(buffer, infoCol, infoY, maxY, player);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, buffer.getWidth(), maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, buffer.getWidth(), maxY);
    }

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param buffer the TUI screen buffer to render to
     * @param x the starting X coordinate
     * @param y the starting Y coordinate
     * @param maxY the maximum Y coordinate
     * @param nickname the nickname of the enemy player
     * @param playerData the data of the enemy ship
     */
    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;
        
        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    /**
     * Renders the combat zone card from the game snapshot.
     *
     * @return the {@link CombatZone} card, or null if not available
     */
    private CombatZone renderCardFromSnapshot() {
        
        
        return null;
    }

    /**
     * Returns a status message about the cargo removal process for the given player.
     *
     * @param player the player for whom the status message is generated
     * @return a string describing the current cargo removal status
     */
    private String getCargoRemovalStatusMessage(Player player) {
        try {
            
            
            return "💀 ZONE 2 PENALTY: Remove required cargo!";
        } catch (Exception e) {
            return "💀 Zone 2 penalty in progress...";
        }
    }

    /**
     * Renders information about the cargo and battery removal penalty and selection progress.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderCargoRemovalInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "💀 Zone 2 Combat Penalty:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        
        String penalizedPlayer = (gameSnapshot != null && gameSnapshot.getWeakPlayer() != null) ? gameSnapshot.getWeakPlayer() : "?";
        buffer.writeString(startX + 2, currentY++, "Penalized Player: " + penalizedPlayer, TUIRenderer.COLOR_RED);
        currentY++;

        
        String currentPhase = "REMOVING CARGO";
        buffer.writeString(startX + 2, currentY++, String.format("Current Phase: %s", currentPhase), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        
        currentY = renderCargoRequirements(buffer, startX, currentY, maxY);

        
        currentY = renderBatteryRequirements(buffer, startX, currentY, maxY);

        
        if (currentY < maxY - 8) {
            currentY = renderPlayerCargoAndBatteries(buffer, startX, currentY, maxY, player);
        }

        return currentY;
    }

    /**
     * Renders the cargo requirements for removal.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @return the updated Y coordinate after rendering
     */
    private int renderCargoRequirements(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "📦 Cargo to remove:", TUIRenderer.COLOR_CYAN);

        
        if (gameSnapshot != null && gameSnapshot.getCargoToRemove() != null && !gameSnapshot.getCargoToRemove().isEmpty()) {
            
            HashMap<Color, Integer> cargoCount = new HashMap<>();
            for (Color color : gameSnapshot.getCargoToRemove()) {
                cargoCount.put(color, cargoCount.getOrDefault(color, 0) + 1);
            }
            for (Color color : cargoCount.keySet()) {
                String colorName = getColorName(color);
                int count = cargoCount.get(color);
                buffer.writeString(startX + 4, currentY++, String.format("• %d x %s", count, colorName), TUIRenderer.COLOR_BRIGHT_WHITE);
            }
        } else {
            buffer.writeString(startX + 4, currentY++, "No cargo to remove", TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        return currentY + 1;
    }

    /**
     * Renders the battery requirements for removal.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @return the updated Y coordinate after rendering
     */
    private int renderBatteryRequirements(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 6) return currentY;

        buffer.writeString(startX + 2, currentY++, "🔋 Batteries to remove:", TUIRenderer.COLOR_CYAN);

        
        int batteriesToRemove = (gameSnapshot != null) ? gameSnapshot.getBatteriesToRemove() : 0;
        buffer.writeString(startX + 4, currentY++, String.format("• %d batteries to remove", batteriesToRemove), TUIRenderer.COLOR_BRIGHT_WHITE);

        
        

        return currentY + 1;
    }

    /**
     * Renders the player's current cargo and battery resources.
     *
     * @param buffer  the TUI screen buffer to render to
     * @param startX  the starting X coordinate
     * @param currentY the current Y coordinate
     * @param maxY    the maximum Y coordinate
     * @param player  the current player
     * @return the updated Y coordinate after rendering
     */
    private int renderPlayerCargoAndBatteries(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "🎒 Your Current Resources:", TUIRenderer.COLOR_CYAN);

        
        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);
        if (!cargoHolds.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Cargo Holds:", TUIRenderer.COLOR_WHITE);
            for (int i = 0; i < cargoHolds.size() && currentY < maxY - 3; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point position = cargoHolds.get(i).getValue();

                String cargoContent = renderCargoHoldContent(cargoHold);
                buffer.writeString(startX + 6, currentY++, String.format("Hold %d at (%d,%d): %s",
                        i + 1, position.x, position.y, cargoContent), TUIRenderer.COLOR_BRIGHT_WHITE);
            }
        }

        
        if (currentY < maxY - 4) {
            List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
            if (!batteries.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "Battery Components:", TUIRenderer.COLOR_WHITE);
                for (int i = 0; i < batteries.size() && currentY < maxY - 2; i++) {
                    BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                    Point position = batteries.get(i).getValue();

                    buffer.writeString(startX + 6, currentY++, String.format("%s at (%d,%d): %d available",
                            battery.getClass().getSimpleName(), position.x, position.y, battery.getAvailability()), TUIRenderer.COLOR_YELLOW);
                }
            }
        }

        return currentY + 1;
    }

    /**
     * Renders the content of a cargo hold as a string summary.
     *
     * @param cargoHold the {@link CargoHold} to summarize
     * @return a string describing the cargo hold's contents
     */
    private String renderCargoHoldContent(CargoHold cargoHold) {
        if (cargoHold.getCargo().isEmpty()) {
            return "Empty";
        }

        StringBuilder content = new StringBuilder();
        HashMap<Color, Integer> cargoCount = new HashMap<>();

        
        for (Color cargo : cargoHold.getCargo()) {
            cargoCount.put(cargo, cargoCount.getOrDefault(cargo, 0) + 1);
        }

        boolean first = true;
        for (Color color : cargoCount.keySet()) {
            if (!first) content.append(", ");
            content.append(String.format("%dx%s", cargoCount.get(color), getColorName(color)));
            first = false;
        }

        return content.toString();
    }

    /**
     * Returns the color name as a string for a given {@link Color} object.
     *
     * @param color the color object
     * @return the color name as a string
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.YELLOW)) return "Yellow";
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
                quit                                - Exit the game
                remove cargo <color> <row> <col>    - Remove cargo from hold
                add cargo <color> <row> <col>       - Add cargo back to hold
                remove battery <row> <col>          - Select battery for removal
                ready                               - Finish
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "📦 REMOVE CARGO 📦";
    }
}
