package org.example.View.TUI.StateViews;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedStation;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for displaying the land station (abandoned station) state, including ship status, player eligibility,
 * enemy ships, and available commands. Renders the abandoned station card, player ships,
 * and relevant information for the abandoned station exploration phase.
 */
public class LandStationTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the land station (abandoned station) phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a LandStationTUIView with no initial game snapshot.
     */
    public LandStationTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the land station view.
     *
     * @param gameSnapshot the snapshot of the game state during the land station phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the land station state view, including ship status, player eligibility, enemy ships,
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
            System.out.println("ERRORE: GameSnapshot non disponibile per LandStationTUIView");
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
        if (gameSnapshot.getAbandonedStationCard() != null) {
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

        renderLandingStatusMessage(buffer, player, rightCol, ry++);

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
     * Renders the landing status message for the player, including eligibility and turn status.
     *
     * @param buffer     the TUI screen buffer to render to
     * @param player     the player for whom the status message is generated
     * @param currX      the X coordinate to start rendering
     * @param currY      the Y coordinate to start rendering
     */
    private void renderLandingStatusMessage(TUIScreenBuffer buffer, Player player, int currX, int currY) {
        List<String> enoughAstroPlayers = gameSnapshot.getEnoughAstroPlayers();
        List<Player> passedPlayers = gameSnapshot.getPlayersWhoPassed();
        List<String> passedNicknames = new ArrayList<>();
        String currentPlayer = gameSnapshot.getCurrentPlayer() != null ? gameSnapshot.getCurrentPlayer().getNickname() : null;
        String terminalPlayer = player.getNickname();

        if (passedPlayers != null) {
            for (Player passedPlayer : passedPlayers) {
                passedNicknames.add(passedPlayer.getNickname());
            }
        }

        if(currentPlayer != null && currentPlayer.equals(terminalPlayer)){
            buffer.writeString(currX, currY++, "🚀 Do you want to land on the station?", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
        else if(passedNicknames.contains(terminalPlayer)){
            buffer.writeString(currX, currY++, "❌ You've already passed", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }
        else if(enoughAstroPlayers != null && !enoughAstroPlayers.contains(terminalPlayer)){
            buffer.writeString(currX, currY++, "❌ You don't have enough astros", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;
        }

        int landingIndex = gameSnapshot.getLandingPlayer();
        if(landingIndex == -1 && currentPlayer != null){
            buffer.writeString(currX, currY++, String.format("💭 %s is choosing..", currentPlayer), TUIRenderer.COLOR_BRIGHT_CYAN);
        }
    }

    /**
     * Renders the abandoned station card from the game snapshot.
     *
     * @param buffer      the TUI screen buffer to render to
     * @param cardStartX  the X coordinate to start rendering the card
     * @param cardStartY  the Y coordinate to start rendering the card
     * @param maxY        the maximum Y position for rendering
     * @return the number of lines rendered for the card
     */
    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedStationCard();
        AbandonedStation tempCard;

        if (cardData != null && "AbandonedStation".equals(cardData.getCardType())) {
            tempCard = new AbandonedStation(
                    cardData.getNeededAstros() != null ? cardData.getNeededAstros() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCargos() != null ? cardData.getCargos() : new java.util.ArrayList<>(),
                    cardData.getId(),
                    cardData.getLevel()
            );
            AbandonedStationTUIView cardView = new AbandonedStationTUIView();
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

    /**
     * Returns a string listing the available commands in the land station state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                pass     - Skip
                ready    - Finish
                quit     - Exit the game
                """;
    }

    /**
     * Returns the title of the land station state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🏭 EXPLORE ABANDONED STATION 🏭";
    }
}