package org.example.View.TUI.StateViews;

import java.util.List;
import java.util.Map;

import org.example.AdventureCard.StarDust;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.StardustTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for displaying the Star Dust state, allowing players to view ship status, enemy ships,
 * card effects, player readiness, and available commands during a Star Dust encounter.
 */
public class StarDustStateTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the Star Dust phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a StarDustStateTUIView with no initial game snapshot.
     */
    public StarDustStateTUIView() {
        gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the Star Dust view.
     *
     * @param gameSnapshot the snapshot of the game state during the Star Dust phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the Star Dust state view, including ship status, enemy ships, card effects, player readiness,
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
            System.out.println("ERRORE: GameSnapshot non disponibile per StarDustStateTUIView");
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
        if (gameSnapshot.getStarDustCard() != null) {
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

        ry = renderStarDustStatusMessage(buffer, rightCol, ry, maxY, player);
        ry = renderReadyPlayersInfo(buffer, rightCol, ry, maxY);
        renderRecentActions(buffer, rightCol, ry, maxY);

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
        buffer.writeString(x, y, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    /**
     * Renders the Star Dust card from the game snapshot.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param cardStartX  the X coordinate to start rendering the card
     * @param cardStartY  the Y coordinate to start rendering the card
     * @param maxY        the maximum Y position for rendering
     * @return the number of lines rendered for the card
     */
    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getStarDustCard();
        StarDust tempCard;

        if (cardData != null && "StarDust".equals(cardData.getCardType())) {
            tempCard = new StarDust(
                    cardData.getId(),
                    cardData.getLevel()
            );

            StardustTUIView cardView = new StardustTUIView();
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
     * Renders the status message for the Star Dust encounter for the player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player for whom the status is rendered
     * @return the updated Y position after rendering
     */
    private int renderStarDustStatusMessage(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX, currentY++, "✨ STAR DUST ENCOUNTER ✨", TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        boolean isPlayerReady = readyPlayers != null && readyPlayers.contains(player.getNickname());

        if (isPlayerReady) {
            buffer.writeString(startX, currentY++, "✅ You are ready!", TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 2, currentY++, "Waiting for other players...", TUIRenderer.COLOR_WHITE);
        } else {
            buffer.writeString(startX, currentY++, "⏰ Type ready to continue!", TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 2, currentY++, "Use 'ready' command when prepared", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        return currentY + 1;
    }

    /**
     * Renders information about which players are ready during the Star Dust phase.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param startX   the X coordinate to start rendering
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @return the updated Y position after rendering
     */
    private int renderReadyPlayersInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 10) return currentY;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        int totalPlayers = gameSnapshot.getRanking().size();

        if (readyPlayers != null && totalPlayers > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Ready: %d/%d players", readyPlayers.size(), totalPlayers), TUIRenderer.COLOR_WHITE);
            currentY++;

            buffer.writeString(startX + 2, currentY++, "Ready Players:", TUIRenderer.COLOR_CYAN);
            if (readyPlayers.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "• None yet", TUIRenderer.COLOR_BRIGHT_BLACK);
            } else {
                for (String playerName : readyPlayers) {
                    buffer.writeString(startX + 4, currentY++, String.format("• %s ✓", playerName), TUIRenderer.COLOR_GREEN);
                }
            }
            currentY++;

            buffer.writeString(startX + 2, currentY++, "Waiting for:", TUIRenderer.COLOR_CYAN);
            if (gameSnapshot.getRanking() != null) {
                boolean anyWaiting = false;
                for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                    String playerName = gameSnapshot.getRanking().get(i).getKey().getNickname();
                    if (!readyPlayers.contains(playerName)) {
                        buffer.writeString(startX + 4, currentY++, String.format("• %s ⏳", playerName), TUIRenderer.COLOR_YELLOW);
                        anyWaiting = true;
                    }
                }
                if (!anyWaiting) {
                    buffer.writeString(startX + 4, currentY++, "• All players ready!", TUIRenderer.COLOR_BRIGHT_GREEN);
                }
            }
        }

        return currentY + 1;
    }

    /**
     * Renders recent actions taken by players during the Star Dust phase.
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
            String actionText = "";
            if (lastAction.equals("ready")) {
                actionText = String.format("%s is ready to continue", lastActionPlayer);
                buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    /**
     * Returns a string listing the available commands in the Star Dust state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                ready   - Finish
                quit    - Exit the game
                """;
    }

    /**
     * Returns the title of the Star Dust state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "✨ STAR DUST ✨";
    }
}