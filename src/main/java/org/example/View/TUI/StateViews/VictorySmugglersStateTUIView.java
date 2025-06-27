package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.AdventureCard.Smugglers;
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

/**
 * TUI view for displaying the Victory Smugglers state, allowing players to collect cargo after defeating smugglers,
 * view ship status, enemy ships, cargo holds, and available commands.
 */
public class VictorySmugglersStateTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the Victory Smugglers phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a VictorySmugglersStateTUIView with no initial game snapshot.
     */
    public VictorySmugglersStateTUIView() {
        gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the Victory Smugglers view.
     *
     * @param gameSnapshot the snapshot of the game state during the Victory Smugglers phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the Victory Smugglers state view, including ship status, enemy ships, cargo holds, cargo collection,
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
            System.out.println("ERRORE: GameSnapshot non disponibile per VictorySmugglersStateTUIView");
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

        ry = renderVictoryStatusMessage(buffer, rightCol, ry, maxY, player);
        ry = renderCargoCollectionInfo(buffer, rightCol, ry, maxY, player);
        ry = renderRecentActions(buffer, rightCol, ry, maxY);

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
     * Renders the smugglers card from the game snapshot.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param cardStartX  the X coordinate to start rendering the card
     * @param cardStartY  the Y coordinate to start rendering the card
     * @param maxY        the maximum Y position for rendering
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
     * Renders the victory status message for the player during the Victory Smugglers phase.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the status is rendered
     * @return the updated Y position after rendering
     */
    private int renderVictoryStatusMessage(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        org.example.Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null) {
            if (currentPlayer.getNickname().equals(player.getNickname())) {
                buffer.writeString(startX, currentY++, "🏆 YOUR TURN: Collect victory cargo!", TUIRenderer.COLOR_BRIGHT_GREEN);
                buffer.writeString(startX + 2, currentY++, "Victory over the smugglers brings rewards!", TUIRenderer.COLOR_BRIGHT_CYAN);
            } else {
                buffer.writeString(startX, currentY++, String.format("⏳ %s is collecting cargo...", currentPlayer.getNickname()), TUIRenderer.COLOR_YELLOW);
                buffer.writeString(startX + 2, currentY++, "Wait for your turn to collect rewards", TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    /**
     * Renders information about cargo collection for the player during the Victory Smugglers phase.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the information is rendered
     * @return the updated Y position after rendering
     */
    private int renderCargoCollectionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        org.example.Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname())) {
            buffer.writeString(startX, currentY++, "🏆 Victory Cargo Collection:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            currentY++;

            currentY = renderCargoProgress(buffer, startX, currentY, maxY);
            currentY = renderCargoHoldsInfo(buffer, startX, currentY, maxY, player);
            currentY = renderCargoRules(buffer, startX, currentY, maxY);
        } else {
            buffer.writeString(startX, currentY++, "🏆 Awaiting cargo collection...", TUIRenderer.COLOR_BRIGHT_PURPLE);
            if (currentPlayer != null) {
                buffer.writeString(startX + 2, currentY++, String.format("%s is collecting smugglers' cargo", currentPlayer.getNickname()), TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    /**
     * Renders the progress of cargo collection for the player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @return the updated Y position after rendering
     */
    private int renderCargoProgress(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 8) return currentY;

        List<Color> cargoToAdd = gameSnapshot.getCargoToAdd();
        int lostDays = gameSnapshot.getLostDays();

        buffer.writeString(startX + 2, currentY++, "📊 Collection Progress:", TUIRenderer.COLOR_BRIGHT_CYAN);

        if (cargoToAdd != null && !cargoToAdd.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Cargo to collect:", TUIRenderer.COLOR_BRIGHT_GREEN);
            String cargoList = cargoToAdd.stream().map(this::getColorName).collect(Collectors.joining(", "));
            buffer.writeString(startX + 6, currentY++, cargoList, TUIRenderer.COLOR_WHITE);
        } else {
            buffer.writeString(startX + 4, currentY++, "✅ All cargo collected!", TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        if (lostDays > 0) {
            buffer.writeString(startX + 4, currentY++, String.format("⏰ Days Lost: %d", lostDays), TUIRenderer.COLOR_RED);
        }

        boolean canFinish = cargoToAdd == null || cargoToAdd.isEmpty();
        if (canFinish) {
            buffer.writeString(startX + 4, currentY++, "✅ Ready to finish victory!", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            buffer.writeString(startX + 4, currentY++, "⚠️ Collect remaining cargo or forfeit", TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    /**
     * Renders information about the player's cargo holds.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player whose cargo holds are being shown
     * @return the updated Y position after rendering
     */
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

                String specialText = cargoHold.getSpecial() ? " (Special)" : "";
                String cargoInfo = String.format("• Hold %d at (%d,%d)%s:", i, pos.x, pos.y, specialText);
                buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);

                String spaceInfo = String.format("  Space: %d/%d", cargoHold.getCargo().size(), cargoHold.getSize());
                String contents = formatCargoHoldContents(cargoHold);
                buffer.writeString(startX + 6, currentY++, spaceInfo + " - " + contents, TUIRenderer.COLOR_BRIGHT_WHITE);

                if (i < cargoHolds.size() - 1) currentY++;
            }
        }

        return currentY + 1;
    }

    /**
     * Renders the rules for cargo collection during the Victory Smugglers phase.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @return the updated Y position after rendering
     */
    private int renderCargoRules(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "💡 Cargo Rules:", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, "• Red cargo requires Special cargo holds", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Other colors fit in any cargo hold", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Use 'remove cargo' to undo placements", TUIRenderer.COLOR_WHITE);

        return currentY + 1;
    }

    /**
     * Renders recent actions taken by players during the Victory Smugglers phase.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @return the updated Y position after rendering
     */
    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4) return currentY;

        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText;
            switch (lastAction) {
                case "addCargo":
                    actionText = String.format("%s added smugglers' cargo to hold", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "removeCargo":
                    actionText = String.format("%s removed cargo back to loot", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
                    break;
                case "finishVictory":
                    actionText = String.format("%s completed smugglers victory", lastActionPlayer);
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
     * Formats the contents of a cargo hold for display.
     *
     * @param cargoHold the cargo hold to format
     * @return the formatted contents as a string
     */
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

    /**
     * Returns the color name for a given Color object.
     *
     * @param color the Color object
     * @return the color name as a string
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        return "Unknown";
    }

    /**
     * Returns a string listing the available commands in the Victory Smugglers state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                add cargo <color> <row>           - Add smugglers' cargo to hold
                remove cargo <color> <row> <col>  - Remove cargo from hold
                ready                             - Finish
                quit                              - Exit the game
                """;
    }

    /**
     * Returns the title of the Victory Smugglers state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🏆 VICTORY SMUGGLERS 🏆";
    }
}