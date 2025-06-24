package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.AbandonedShip.AbandonedShipState;
import org.example.States.AbandonedShip.LandShip;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.AbandonedShipTUIView;
import org.example.AdventureCard.AbandonedShip;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.util.List;
import java.util.stream.Collectors;

public class LandShipTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public LandShipTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public LandShipTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Colonna sinistra - Navi
        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;

        // Nave del giocatore
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        // Navi nemiche
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(Collectors.toList());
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

        // Dettagli nave
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra - Carta e Info
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        LandShip landShipState = null;
        if(game != null && game.getCurrState() instanceof LandShip)
            landShipState = (LandShip) game.getCurrState();

        // Carta Abandoned Ship
        if (gameSnapshot != null && gameSnapshot.getAbandonedShipCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        else if (landShipState != null && landShipState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, landShipState.getCard());
            ry += 12;
        }

        // Comandi disponibili
        ry++;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Stato attuale
        if (landShipState != null) {
            String statusMsg = getLandingStatusMessage(landShipState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderLandingInfo(buffer, rightCol, ry, maxY, landShipState, player);
        }
    }

    private String getLandingStatusMessage(LandShip landShipState, Player player) {
        try {
            if (landShipState.hasSomeoneChosen()) {
                Player chosenPlayer = landShipState.getPlayerWhoChose();
                if (chosenPlayer != null) {
                    return "✅ " + chosenPlayer.getNickname() + " has decided to LAND on the abandoned ship!";
                }
            } else {
                if (landShipState.isPlayerTurn(player)) {
                    return "🚀 YOUR TURN: Choose to land on the abandoned ship or pass!";
                } else {
                    Player currentPlayer = landShipState.getCurrentPlayerObject();
                    if (currentPlayer != null) {
                        return String.format("⏳ WAITING: %s's turn to decide", currentPlayer.getNickname());
                    }
                }
            }
        } catch (Exception e) {
            return "🚀 Landing decision in progress...";
        }
        return "";
    }

    private int renderLandingInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandShip landShipState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🚀 Abandoned Ship Landing:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sulla missione
        AbandonedShip card = landShipState.getCard();
        if (card != null) {
            buffer.writeString(startX + 2, currentY++, "📋 Mission Requirements:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, String.format("Required Astronauts: %d", card.getNumNeededAstronaut()), TUIRenderer.COLOR_WHITE);
            buffer.writeString(startX + 4, currentY++, String.format("Reward: %d credits", card.getReward()), TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 4, currentY++, String.format("Days Lost: %d", card.getLostDays()), TUIRenderer.COLOR_RED);
            currentY++;
        }

        // Stato del giocatore corrente
        currentY = renderPlayerEligibility(buffer, startX, currentY, maxY, landShipState, player);

        // Stato degli altri giocatori
        if (currentY < maxY - 8) {
            currentY = renderOtherPlayersStatus(buffer, startX, currentY, maxY, landShipState, player);
        }

        return currentY;
    }

    private int renderPlayerEligibility(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandShip landShipState, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "👨‍🚀 Your Landing Status:", TUIRenderer.COLOR_CYAN);

        // Conta astronauti disponibili
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        int availableAstronauts = 0;
        for (MutablePair<Component, Point> cabinPair : cabins) {
            Cabine cabin = (Cabine) cabinPair.getKey();
            availableAstronauts += cabin.getNumAstronauts();
        }

        buffer.writeString(startX + 4, currentY++, String.format("Available Astronauts: %d", availableAstronauts), TUIRenderer.COLOR_WHITE);

        AbandonedShip card = landShipState.getCard();
        if (card != null) {
            boolean canLand = availableAstronauts >= card.getNumNeededAstronaut();
            String eligibilityText = canLand ? "✅ ELIGIBLE to land" : "❌ NOT ENOUGH astronauts";
            String eligibilityColor = canLand ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, eligibilityText, eligibilityColor);

            // Status specifico del giocatore
            if (landShipState.hasSomeoneChosen()) {
                Player chosenPlayer = landShipState.getPlayerWhoChose();
                if (chosenPlayer != null && chosenPlayer.equals(player)) {
                    buffer.writeString(startX + 4, currentY++, "🎯 You chose to land! Mission starting...", TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    buffer.writeString(startX + 4, currentY++, "⏳ Mission will proceed without you", TUIRenderer.COLOR_BRIGHT_BLACK);
                }
            } else if (landShipState.hasPlayerPassed(player)) {
                buffer.writeString(startX + 4, currentY++, "👋 You have passed on this mission", TUIRenderer.COLOR_BRIGHT_BLACK);
            } else if (landShipState.isPlayerTurn(player)) {
                if (canLand) {
                    buffer.writeString(startX + 4, currentY++, "• Use 'ready' to land on the ship", TUIRenderer.COLOR_GREEN);
                    buffer.writeString(startX + 4, currentY++, "• Use 'pass' to skip this mission", TUIRenderer.COLOR_YELLOW);
                } else {
                    buffer.writeString(startX + 4, currentY++, String.format("• Need %d more astronauts to land", card.getNumNeededAstronaut() - availableAstronauts), TUIRenderer.COLOR_RED);
                    buffer.writeString(startX + 4, currentY++, "• Use 'pass' to skip this mission", TUIRenderer.COLOR_YELLOW);
                }
            } else {
                buffer.writeString(startX + 4, currentY++, "• Wait for your turn", TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        }

        return currentY + 1;
    }

    private int renderOtherPlayersStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandShip landShipState, Player currentPlayer) {
        if (currentY >= maxY - 6) return currentY;

        buffer.writeString(startX + 2, currentY++, "👥 Other Players:", TUIRenderer.COLOR_CYAN);

        List<Player> otherPlayers = game.getPlayers().stream()
                .filter(p -> !p.equals(currentPlayer))
                .collect(Collectors.toList());

        for (Player player : otherPlayers) {
            if (currentY >= maxY - 2) break;

            String status;
            String color;

            if (landShipState.hasSomeoneChosen()) {
                Player chosenPlayer = landShipState.getPlayerWhoChose();
                if (chosenPlayer != null && chosenPlayer.equals(player)) {
                    status = "🎯 Landed on ship";
                    color = TUIRenderer.COLOR_BRIGHT_GREEN;
                } else {
                    status = "⏳ Waiting";
                    color = TUIRenderer.COLOR_BRIGHT_BLACK;
                }
            } else if (landShipState.hasPlayerPassed(player)) {
                status = "👋 Passed";
                color = TUIRenderer.COLOR_BRIGHT_BLACK;
            } else if (landShipState.isPlayerTurn(player)) {
                status = "🤔 Deciding...";
                color = TUIRenderer.COLOR_BRIGHT_YELLOW;
            } else {
                status = "⏳ Waiting";
                color = TUIRenderer.COLOR_WHITE;
            }

            // Mostra astronauti disponibili
            List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
            int availableAstronauts = 0;
            for (MutablePair<Component, Point> cabinPair : cabins) {
                Cabine cabin = (Cabine) cabinPair.getKey();
                availableAstronauts += cabin.getNumAstronauts();
            }

            buffer.writeString(startX + 4, currentY++, String.format("%s - %s (%d astronauts)",
                    player.getNickname(), status, availableAstronauts), color);
        }

        return currentY + 1;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedShipCard();
        if (cardData != null && "AbandonedShip".equals(cardData.getCardType())) {
            AbandonedShip tempCard = new AbandonedShip(
                    cardData.getNumNeededAstronaut() != null ? cardData.getNumNeededAstronaut() : 0,
                    cardData.getReward() != null ? cardData.getReward() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            AbandonedShipTUIView cardView = new AbandonedShipTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, AbandonedShip card) {
        if(card != null){
            AbandonedShipTUIView cardView = new AbandonedShipTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "🚀 Abandoned Ship Card", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                ready - Land on the abandoned ship (requires enough astronauts)
                pass - Skip this mission and continue journey
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚀 LAND SHIP - Explore the abandoned ship! 🚀";
    }
}