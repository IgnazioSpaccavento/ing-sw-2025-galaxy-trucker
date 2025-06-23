package org.example.View.TUI.StateViews;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.AbandonedStation.LandStation;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.AdventureCard.AbandonedStation;
import org.example.Network.DTO.AdventureCardData;

import java.awt.*;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

public class LandStationTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public LandStationTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Colonna sinistra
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
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(java.util.stream.Collectors.toList());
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

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        LandStation landState = null;
        if(game != null && game.getCurrState() instanceof LandStation)
            landState = (LandStation) game.getCurrState();

        // Carta Abandoned Station
        if (gameSnapshot != null && gameSnapshot.getAbandonedStationCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        else if (landState != null && landState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, landState.getCard());
            ry += 12;
        }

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
        if (landState != null) {
            String statusMsg = getLandingStatusMessage(landState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderStationLandingInfo(buffer, rightCol, ry, maxY, landState, player);
        }
    }

    private String getLandingStatusMessage(LandStation landState, Player player) {
        try {
            int playerIndex = game.getPlayerIndex(player);
            int currentTurn = landState.getCurrentPlayerTurn();

            if (currentTurn == -1) {
                return "✅ Station landing phase completed!";
            }

            if (currentTurn == playerIndex) {
                return "🚀 YOUR TURN: Choose to land at the station or pass!";
            } else {
                String currentPlayerName = "Unknown";
                if (currentTurn < game.getPlayers().size()) {
                    currentPlayerName = game.getPlayers().get(currentTurn).getNickname();
                }
                return String.format("⏳ WAITING: %s's turn to decide", currentPlayerName);
            }
        } catch (Exception e) {
            return "🏭 Station docking available...";
        }
    }

    private int renderStationLandingInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandStation landState, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "🏭 Abandoned Station Landing:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sulla stazione
        AbandonedStation card = landState.getCard();
        if (card != null) {
            buffer.writeString(startX + 2, currentY++, "📋 Station Requirements:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, String.format("Required Astronauts: %d", card.getNeededAstros()), TUIRenderer.COLOR_WHITE);
            buffer.writeString(startX + 4, currentY++, String.format("Days Lost if Landing: %d", card.getLostDays()), TUIRenderer.COLOR_WHITE);
            currentY++;

            // Ricompense disponibili
            if (card.getCargoList() != null && !card.getCargoList().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, "🎁 Available Rewards:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < card.getCargoList().size() && currentY < maxY - 3; i++) {
                    String cargoColor = getColorName(card.getCargoList().get(i));
                    buffer.writeString(startX + 4, currentY++, String.format("• %s Cargo", cargoColor), getColorCode(card.getCargoList().get(i)));
                }
                currentY++;
            }
        }

        // Stato del giocatore corrente
        currentY = renderPlayerLandingStatus(buffer, startX, currentY, maxY, landState, player);

        // Coda giocatori
        if (currentY < maxY - 3) {
            currentY = renderPlayerQueue(buffer, startX, currentY, maxY, landState);
        }

        return currentY + 1;
    }

    private int renderPlayerLandingStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandStation landState, Player player) {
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

        AbandonedStation card = landState.getCard();
        if (card != null) {
            boolean canLand = availableAstronauts >= card.getNeededAstros();
            String eligibilityText = canLand ? "✅ ELIGIBLE to land" : "❌ NOT ENOUGH astronauts";
            String eligibilityColor = canLand ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, eligibilityText, eligibilityColor);

            if (landState.isPlayerTurn(player)) {
                if (canLand) {
                    buffer.writeString(startX + 4, currentY++, "• Use 'ready' to land at the station", TUIRenderer.COLOR_GREEN);
                    buffer.writeString(startX + 4, currentY++, "• Use 'pass' to skip this station", TUIRenderer.COLOR_YELLOW);
                } else {
                    buffer.writeString(startX + 4, currentY++, String.format("• Need %d more astronauts", card.getNeededAstros() - availableAstronauts), TUIRenderer.COLOR_RED);
                    buffer.writeString(startX + 4, currentY++, "• Use 'pass' to skip this station", TUIRenderer.COLOR_YELLOW);
                }
            } else {
                buffer.writeString(startX + 4, currentY++, "• Wait for your turn", TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        }

        return currentY + 1;
    }

    private int renderPlayerQueue(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandStation landState) {
        if (currentY >= maxY - 5) return currentY;

        Deque<Integer> queue = landState.getEnoughAstroPlayers();
        if (queue == null || queue.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "🏁 All eligible players have decided", TUIRenderer.COLOR_BRIGHT_GREEN);
            return currentY;
        }

        buffer.writeString(startX + 2, currentY++, "📋 Landing Queue:", TUIRenderer.COLOR_CYAN);
        currentY++;

        Integer[] queueArray = queue.toArray(new Integer[0]);
        int maxToShow = Math.min(queueArray.length, Math.min(5, maxY - currentY - 2));

        for (int i = 0; i < maxToShow; i++) {
            int playerIndex = queueArray[i];
            if (playerIndex < game.getPlayers().size()) {
                String playerName = game.getPlayers().get(playerIndex).getNickname();
                String prefix = (i == 0) ? "→ " : "  ";
                String status = (i == 0) ? " (Current Turn)" : "";
                String color = (i == 0) ? TUIRenderer.COLOR_BRIGHT_YELLOW : TUIRenderer.COLOR_WHITE;

                buffer.writeString(startX + 4, currentY++, String.format("%s%d. %s%s", prefix, i + 1, playerName, status), color);
            }
        }

        if (queueArray.length > maxToShow) {
            buffer.writeString(startX + 4, currentY++, String.format("  ... and %d more players", queueArray.length - maxToShow), TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        return currentY;
    }

    private String getColorName(java.awt.Color color) {
        if (color.equals(java.awt.Color.RED)) return "Red";
        if (color.equals(java.awt.Color.BLUE)) return "Blue";
        if (color.equals(java.awt.Color.GREEN)) return "Green";
        if (color.equals(java.awt.Color.YELLOW)) return "Yellow";
        if (color.equals(java.awt.Color.MAGENTA)) return "Purple";
        if (color.equals(java.awt.Color.CYAN)) return "Cyan";
        if (color.equals(java.awt.Color.ORANGE)) return "Orange";
        if (color.equals(java.awt.Color.PINK)) return "Pink";
        return "Unknown";
    }

    private String getColorCode(java.awt.Color color) {
        if (color.equals(java.awt.Color.RED)) return TUIRenderer.COLOR_RED;
        if (color.equals(java.awt.Color.BLUE)) return TUIRenderer.COLOR_BLUE;
        if (color.equals(java.awt.Color.GREEN)) return TUIRenderer.COLOR_GREEN;
        if (color.equals(java.awt.Color.YELLOW)) return TUIRenderer.COLOR_YELLOW;
        if (color.equals(java.awt.Color.MAGENTA)) return TUIRenderer.COLOR_PURPLE;
        if (color.equals(java.awt.Color.CYAN)) return TUIRenderer.COLOR_CYAN;
        return TUIRenderer.COLOR_WHITE;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedStationCard();
        if (cardData != null && "AbandonedStation".equals(cardData.getCardType())) {
            AbandonedStation tempCard = new AbandonedStation(
                    cardData.getNeededAstros() != null ? cardData.getNeededAstros() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCargos() != null ? cardData.getCargos() : new java.util.ArrayList<>(),
                    cardData.getId(),
                    cardData.getLevel()
            );
            AbandonedStationTUIView cardView = new AbandonedStationTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, AbandonedStation card) {
        if(card != null){
            AbandonedStationTUIView cardView = new AbandonedStationTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "🏭 Abandoned Station Card", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                ready - Land at the station (requires enough astronauts)
                pass - Skip this station and continue journey
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏭 LAND STATION - Dock at the abandoned station! 🏭";
    }
}
