package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedShipTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for displaying the land ship (abandoned ship) state, including ship status, player eligibility,
 * enemy ships, and available commands. Renders the abandoned ship card, player ships,
 * and relevant information for the abandoned ship exploration phase.
 */
public class LandShipTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the land ship (abandoned ship) phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a LandShipTUIView with no initial game snapshot.
     */
    public LandShipTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the land ship view.
     *
     * @param gameSnapshot the snapshot of the game state during the land ship phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the land ship state view, including ship status, player eligibility, enemy ships,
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
            System.out.println("ERRORE: GameSnapshot non disponibile per LandShipTUIView");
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
            if (y >= maxY)
                break;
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
            if (y >= maxY)
                break;
            buffer.writeString(startX, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        int cardHeight;
        if (gameSnapshot.getAbandonedShipCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        ry += 3;

        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_GREEN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        if (gameSnapshot.getCurrentPlayer() != null) {
            ry = renderPlayerEligibility(buffer, rightCol, ry, maxY, player);
        }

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
     * Renders the abandoned ship card from the game snapshot.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param cardStartX  the X coordinate to start rendering the card
     * @param cardStartY  the Y coordinate to start rendering the card
     * @param maxY        the maximum Y position for rendering
     * @return the number of lines rendered for the card
     */
    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedShipCard();

        AbandonedShip tempCard = new AbandonedShip(
                cardData.getNumNeededAstronaut(),
                cardData.getReward(),
                cardData.getLostDays(),
                cardData.getId(),
                cardData.getLevel()
        );
        AbandonedShipTUIView cardView = new AbandonedShipTUIView();
        String cardArt = cardView.renderCard(tempCard);
        String[] cardLines = cardArt.split("\\r?\\n");
        int linesRendered = 0;
        for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
            buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            linesRendered++;
        }
        return linesRendered;
    }

    /**
     * Renders the player's eligibility and status for landing on the abandoned ship.
     *
     * @param buffer     the TUI screen buffer to render to
     * @param startX     the X coordinate to start rendering
     * @param currentY   the current Y position for rendering
     * @param maxY       the maximum Y position for rendering
     * @param player     the player whose eligibility is being assessed
     * @return the updated Y position after rendering
     */
    private int renderPlayerEligibility(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "👨‍🚀 Your ship status:", TUIRenderer.COLOR_BRIGHT_CYAN);

        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        int availableAstronauts = 0;
        for (MutablePair<Component, Point> cabinPair : cabins) {
            Cabine cabin = (Cabine) cabinPair.getKey();
            availableAstronauts += cabin.getNumAstronauts();
        }

        buffer.writeString(startX + 4, currentY++, String.format("Astronauts: %d", availableAstronauts), TUIRenderer.COLOR_WHITE);

        if (gameSnapshot.getAbandonedShipCard() != null) {
            boolean canLand = availableAstronauts >= gameSnapshot.getAbandonedShipCard().getNumNeededAstronaut();
            String eligibilityText = canLand ? "✅ You can land" : "❌ No enough astronauts";
            String eligibilityColor = canLand ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, eligibilityText, eligibilityColor);

            Player currentPlayer = gameSnapshot.getCurrentPlayer();
            List<Player> playersWhoPassed = gameSnapshot.getPlayersWhoPassed();
            Player playerWhoChose = gameSnapshot.getPlayerWhoChose();

            if (currentPlayer != null) {
                if (currentPlayer.getNickname().equals(player.getNickname())) {
                    buffer.writeString(startX + 4, currentY++, "🚀 YOUR TURN!", TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    buffer.writeString(startX + 4, currentY++, String.format("⏳ %s's turn", currentPlayer.getNickname()), TUIRenderer.COLOR_YELLOW);
                }
            }

            if(playerWhoChose != null){
                if (playerWhoChose.getNickname().equals(player.getNickname()))
                    buffer.writeString(startX + 4, currentY++, "🎯 You chose to land!", TUIRenderer.COLOR_BRIGHT_GREEN);
                else buffer.writeString(startX + 4, currentY++, String.format("🫣 %s chose to land!", playerWhoChose.getNickname()), TUIRenderer.COLOR_BRIGHT_GREEN);
            }

            if (!playersWhoPassed.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "--- Players who passed ---", TUIRenderer.COLOR_BRIGHT_CYAN);
                for(Player p : playersWhoPassed){
                    buffer.writeString(startX + 6, currentY++, String.format("👀 %s passed!", p.getNickname()), TUIRenderer.COLOR_YELLOW);
                }
            }
        }

        return currentY + 1;
    }

    /**
     * Returns a string listing the available commands in the land ship state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                pass    - Skip
                ready   - Finish
                quit    - Exit the game
                """;
    }

    /**
     * Returns the title of the land ship state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🚀 EXPLORE ABANDONED SHIP 🚀";
    }
}