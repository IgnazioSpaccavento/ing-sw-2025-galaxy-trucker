package org.example.View.TUI.StateViews.CombatZone;

import java.util.Map;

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
 * TUI view for the "Defend Cannon Fire" state in the Combat Zone.
 * <p>
 * This class is responsible for rendering the state where players must defend against cannon fire, including dice rolls, shield usage, and ship part selection.
 * It displays the player's ship, enemy ships, ship details, available commands, cannon fire status, and relevant instructions.
 * </p>
 */
public class DefendCannonFireStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a new DefendCannonFireStateTUIView with no initial game snapshot.
     */
    public DefendCannonFireStateTUIView() {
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
     * Renders the Defend Cannon Fire state to the provided TUI screen buffer.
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

        
        int myIndex = -1;
        if (gameSnapshot.getRanking() != null) {
            for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                if (gameSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    myIndex = i;
                    break;
                }
            }
        }

        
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

        
        AdventureCardData combatZoneCard = gameSnapshot.getCombatZoneCard();
        int cardCol = leftCol + 60; 
        int cardY = startY + 1;
        if (combatZoneCard != null) {
            CombatZoneTUIView cardView = new CombatZoneTUIView();
            String cardArt = cardView.renderCardData(combatZoneCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (String line : cardLines) {
                buffer.writeString(cardCol, cardY++, line, TUIRenderer.COLOR_WHITE);
            }
        }
        
        
        int infoCol = cardCol + 100;
        int infoY = startY + 1;
        
        
        String currentPlayerNick = gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey().getNickname() : null;
        if (currentPlayerNick != null) {
            buffer.writeString(infoCol, infoY++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            infoY++;
        }
        
        if (myIndex == gameSnapshot.getCurrentPlayerIndex()) {
            buffer.writeString(infoCol, infoY++, "It's your turn to defend against cannon fire in the Combat Zone!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else {
            buffer.writeString(infoCol, infoY++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to defend...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
        
        buffer.writeString(infoCol, infoY++, String.format("Current Zone: %d", gameSnapshot.getCurrentZone()), TUIRenderer.COLOR_BRIGHT_CYAN);
        
        if (gameSnapshot.getReadyPlayers() != null && !gameSnapshot.getReadyPlayers().isEmpty()) {
            buffer.writeString(infoCol, infoY++, "Ready Players:", TUIRenderer.COLOR_BRIGHT_GREEN);
            for (String nick : gameSnapshot.getReadyPlayers()) {
                buffer.writeString(infoCol + 2, infoY++, nick, TUIRenderer.COLOR_GREEN);
            }
        }
        
        
        String weakPlayer = gameSnapshot.getWeakPlayer();
        if (weakPlayer != null) {
            buffer.writeString(infoCol, infoY++, String.format("Target Player: %s", weakPlayer), TUIRenderer.COLOR_RED);
        }
        
        
        if (gameSnapshot.getShipParts() != null) {
            buffer.writeString(infoCol, infoY++, String.format("Remaining Cannon Fires: %d", gameSnapshot.getShipParts().size()), TUIRenderer.COLOR_WHITE);
        }
        
        
        Integer dir = gameSnapshot.getCurrentCannonFireDirection();
        Integer dim = gameSnapshot.getCurrentCannonFireDimension();
        if (dir != null && dim != null) {
            buffer.writeString(infoCol, infoY++, "🎯 Current Cannon Fire:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(infoCol + 2, infoY++, String.format("Direction: %s", getDirectionName(dir)), TUIRenderer.COLOR_WHITE);
            String dimensionText = (dim == 1) ? "BIG (Shield cannot block)" : "SMALL (Shield can block)";
            String dimensionColor = (dim == 1) ? TUIRenderer.COLOR_RED : TUIRenderer.COLOR_GREEN;
            buffer.writeString(infoCol + 2, infoY++, String.format("Size: %s", dimensionText), dimensionColor);
        }
        
        Integer dices = gameSnapshot.getDices();
        if (dices != null && dices != -1) {
            buffer.writeString(infoCol + 2, infoY++, String.format("Dice Result: %d", dices), TUIRenderer.COLOR_BRIGHT_YELLOW);
        }
        
        if (Boolean.TRUE.equals(gameSnapshot.getChooseShipPart())) {
            buffer.writeString(infoCol, infoY++, "💥 CANNON HIT! Choose which ship part to lose!", TUIRenderer.COLOR_RED);
            var shipParts = gameSnapshot.getShipParts();
            if (shipParts != null && !shipParts.isEmpty()) {
                buffer.writeString(infoCol + 2, infoY++, "Available choices:", TUIRenderer.COLOR_WHITE);
                for (int i = 0; i < Math.min(shipParts.size(), 5) && infoY < maxY - 2; i++) {
                    var part = shipParts.get(i);
                    buffer.writeString(infoCol + 4, infoY++, String.format("%d. Ship part with %d components", i, part.size()), TUIRenderer.COLOR_YELLOW);
                }
                if (shipParts.size() > 5) {
                    buffer.writeString(infoCol + 4, infoY++, String.format("... and %d more options", shipParts.size() - 5), TUIRenderer.COLOR_BRIGHT_BLACK);
                }
            } else {
                buffer.writeString(infoCol + 2, infoY++, "No ship parts available to lose", TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        } else if (Boolean.TRUE.equals(gameSnapshot.getNeedsDiceThrow())) {
            buffer.writeString(infoCol, infoY++, "🎲 YOUR TURN: Throw dice to defend against cannon fire!", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else if (Boolean.TRUE.equals(gameSnapshot.getCanUseShield())) {
            buffer.writeString(infoCol, infoY++, "🛡️ OPTION: Use shield or take damage!", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
        
        
        infoY++;
        buffer.writeString(infoCol, infoY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(infoCol + 2, infoY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        infoY++;

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, buffer.getWidth(), maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, buffer.getWidth(), maxY);
    }

    /**
     * Returns the name of the direction based on its integer value.
     *
     * @param direction the integer value representing the direction (0=North, 1=East, 2=South, 3=West)
     * @return the name of the direction as a string
     */
    private String getDirectionName(int direction) {
        switch (direction) {
            case 0: return "North";
            case 1: return "East";
            case 2: return "South";
            case 3: return "West";
            default: return "Unknown";
        }
    }

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param shipData the data of the enemy ship
     * @return a string representing the compact summary of the enemy ship
     */
    private String renderCompactEnemyShipFromData(PlayerShipData shipData) {
        StringBuilder sb = new StringBuilder();
        
        if (shipData.getShipGrid() != null) {
            int componentCount = 0;
            for (int i = 0; i < shipData.getShipGrid().length; i++) {
                for (int j = 0; j < shipData.getShipGrid()[i].length; j++) {
                    if (shipData.getShipGrid()[i][j] != null) {
                        componentCount++;
                    }
                }
            }
            sb.append("Ship Components: ").append(componentCount).append("\n");
        }
        
        sb.append("Astronauts: ").append(shipData.getNumAstronaut()).append("\n");
        sb.append("Credits: ").append(shipData.getCredit()).append("\n");
        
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
                throw dice - Roll dice for cannon fire defense
                activate <battery_name> - Use shield to block cannon fire
                choose part ship <index> - Select ship part to lose (when hit)
                """;
    }

    /**
     * Returns the title string for this state, to be displayed at the top of the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🛡️ DEFEND CANNON FIRE - Zone 3 combat penalty! 🛡️";
    }
}

