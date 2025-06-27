package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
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
 * TUI view for displaying the small cannon fire state, allowing players to defend against cannon attacks,
 * view ship status, attack direction, and available commands.
 */
public class SmallCannonFireStateTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the small cannon fire phase.
     */
    private GameStateSnapshot gameSnapshot;
    /**
     * The pirates card associated with the current attack, if any.
     */
    private Pirates card;

    /**
     * Constructs a SmallCannonFireStateTUIView with no initial game snapshot.
     */
    public SmallCannonFireStateTUIView() {
    }

    /**
     * Sets the game state snapshot to be used for rendering the small cannon fire view.
     *
     * @param gameSnapshot the snapshot of the game state during the small cannon fire phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the small cannon fire state view, including ship status, attack direction, defense options,
     * and available commands.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per SmallCannonFireStateTUIView");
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
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();

                if (nickname.equals(player.getNickname())) {
                    continue;
                }

                if (y >= maxY) break;
                buffer.writeString(startX, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, startX, y, maxY, nickname, playerData);
                y += 4;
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
        if (gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        ry += 5;

        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        ry = renderCannonFireInfo(buffer, rightCol, ry++, player);
        buffer.writeString(rightCol-5, ry++, getStatusMessage(player), TUIRenderer.COLOR_BRIGHT_GREEN);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    /**
     * Renders a compact summary of an enemy ship from its data.
     *
     * @param buffer     the TUI screen buffer to render to
     * @param x          the X coordinate to start rendering
     * @param y          the Y coordinate to start rendering
     * @param maxY       the maximum Y position for rendering
     * @param nickname   the nickname of the enemy player
     * @param playerData the data of the enemy player's ship
     */
    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;

        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    /**
     * Returns the status message for the current player during the small cannon fire phase.
     *
     * @param player the player for whom the status message is generated
     * @return the status message as a string
     */
    private String getStatusMessage(Player player) {
        if (gameSnapshot.getChooseShipPart()) {
            return "🔧 Choose which ship part to keep after component destruction!";
        }

        String currentPlayer = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        boolean needsDice = gameSnapshot.getNeedsDiceThrow();

        if (currentPlayer != null && currentPlayer.equals(player.getNickname())) {
            if (needsDice) {
                return "🎲 FIRST DEFEATED TURN: Throw dice for cannon fire!";
            } else {
                return "✅ Dice thrown - waiting for defeated players to defend...";
            }
        } else {
            if (needsDice) {
                return "⏳ Waiting for first defeated player to throw dice...";
            } else {
                return "🛡️ DEFEATED PLAYER: Defend with shield or accept the hit!";
            }
        }
    }

    /**
     * Renders the pirates card from the game snapshot.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param cardStartX  the X coordinate to start rendering the card
     * @param cardStartY  the Y coordinate to start rendering the card
     * @param maxY        the maximum Y position for rendering
     * @return the number of lines rendered for the card
     */
    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPiratesCard();
        if (cardData != null && "Pirates".equals(cardData.getCardType())) {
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
        return 0;
    }

    /**
     * Renders information about the cannon fire, including direction, defense options, and dice status.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param player   the player for whom the information is rendered
     * @return the updated Y position after rendering
     */
    private int renderCannonFireInfo(TUIScreenBuffer buffer, int startX, int currentY, Player player) {
        int direction = gameSnapshot.getCurrentCannonFireDirection();
        String dir;
        switch (direction){
            case 0 -> dir = "↓";
            case 1 -> dir = "←";
            case 2 -> dir = "→";
            case 3 -> dir = "↑";
            default -> dir = "ERROR";
        }
        buffer.writeString(startX + 2, currentY++, "⚠️ Attack Direction:️" + dir, TUIRenderer.COLOR_RED);

        buffer.writeString(startX + 2, currentY++, "🛡️ SMALL CANNON - Shield can block!", TUIRenderer.COLOR_BRIGHT_GREEN);
        currentY++;

        int diceValue = gameSnapshot.getDices();
        boolean needsDice = gameSnapshot.getNeedsDiceThrow();
        if (needsDice) {
            buffer.writeString(startX + 2, currentY++, "🎲 Throw dices!", TUIRenderer.COLOR_WHITE);
        } else {
            buffer.writeString(startX + 2, currentY++, "🎲 Dices result: " + gameSnapshot.getDices(), TUIRenderer.COLOR_WHITE);
        }
        currentY++;

        String terminalPlayer = player.getNickname();
        String currentPlayer = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;

        if (currentPlayer != null && currentPlayer.equals(terminalPlayer) && diceValue > 0 && !needsDice) {
            buffer.writeString(startX + 2, currentY++, "🛡️ Defense Options:", TUIRenderer.COLOR_BRIGHT_CYAN);
            List<MutablePair<Component, Point>> shields = player.getShip().getComponentType(Shield.class);
            if (!shields.isEmpty()) {
                for(int i = 0; i < shields.size(); i++){
                    Shield currShield = (Shield) shields.get(i).getKey();
                    Point coord = shields.get(i).getValue();
                    if(currShield.getDir1() == direction || currShield.getDir2() == direction)
                        buffer.writeString(startX + 4, currentY++, String.format("%d. Shield in: (%d, %d)", i, coord.x, coord.y), TUIRenderer.COLOR_GREEN);
                }

                List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
                int availableBatteries = 0;
                for (MutablePair<Component, Point> battery : batteries) {
                    BatteryComponent bat = (BatteryComponent) battery.getKey();
                    if (bat.getAvailability() > 0) {
                        availableBatteries++;
                    }
                }
                buffer.writeString(startX + 4, currentY++, "🔋 Available batteries: " + availableBatteries, TUIRenderer.COLOR_WHITE);
            } else {
                buffer.writeString(startX + 4, currentY++, "❌ No shield available", TUIRenderer.COLOR_RED);
                buffer.writeString(startX + 4, currentY++, "You must accept the hit", TUIRenderer.COLOR_YELLOW);
            }
        } else if (currentPlayer != null && currentPlayer.equals(terminalPlayer) && needsDice) {
            buffer.writeString(startX + 2, currentY++, "🎲 You need to throw dice first!", TUIRenderer.COLOR_BRIGHT_YELLOW);
        }

        if (gameSnapshot.getChooseShipPart() && currentPlayer != null && currentPlayer.equals(terminalPlayer)) {
            buffer.writeString(startX + 2, currentY++, "🔧 Component Destroyed! Choose ship part:", TUIRenderer.COLOR_BRIGHT_RED);
            List<List<Point>> shipParts = gameSnapshot.getShipParts();
            if (shipParts != null && !shipParts.isEmpty()) {
                for (int i = 0; i < shipParts.size(); i++) {
                    List<Point> part = shipParts.get(i);
                    String partInfo = String.format("  %d. Part with %d components", i, part.size());
                    buffer.writeString(startX + 4, currentY++, partInfo, TUIRenderer.COLOR_WHITE);

                    StringBuilder positions = new StringBuilder("     Positions: ");
                    for (int j = 0; j < Math.min(part.size(), 3); j++) {
                        Point pos = part.get(j);
                        positions.append("(").append(pos.x).append(",").append(pos.y).append(")");
                        if (j < Math.min(part.size(), 3) - 1) positions.append(", ");
                    }
                    if (part.size() > 3) {
                        positions.append("...");
                    }
                    buffer.writeString(startX + 4, currentY++, positions.toString(), TUIRenderer.COLOR_BRIGHT_CYAN);
                }
            }
            currentY++;
        }

        return currentY + 1;
    }

    @Override
    public String renderAvailableCommands() {
        return """
                throw dices                 - Roll dice for cannon attack (FIRST DEFEATED ONLY)
                activate <battery_id>       - Use shield (DEFEATED PLAYERS ONLY)
                pass                        - Accept the cannon hit (DEFEATED PLAYERS ONLY)
                choose ship part <index>    - Choose ship part to keep
                quit                        - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "💥 SMALL CANNON FIRE 💥";
    }
}
