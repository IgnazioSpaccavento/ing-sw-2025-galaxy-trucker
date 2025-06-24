package org.example.View.TUI.StateViews;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.AdventureCard.AbandonedStation;
import org.example.Network.DTO.AdventureCardData;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class LandStationTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private AbandonedStation card;

    public LandStationTUIView(Game game) {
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

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        // Carta Abandoned Station
        if (gameSnapshot != null && gameSnapshot.getAbandonedStationCard() != null) {
            this.card = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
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

        // Enhanced persistent information display
        if (gameSnapshot != null) {
            String statusMsg = getLandingStatusMessage(player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }

            ry = renderStationLandingInfo(buffer, rightCol, ry, maxY, player);

            // Add recent actions for persistence
            ry = renderRecentActions(buffer, rightCol, ry, maxY);
        }
    }

    private String getLandingStatusMessage(Player player) {
        if (gameSnapshot == null) return "";

        try {
            int playerIndex = getPlayerIndex(player);
            int currentTurn = gameSnapshot.getCurrentPlayerTurn();
            int landingPlayer = gameSnapshot.getLandingPlayer();

            if (landingPlayer != -1) {
                Player landingPlayerObj = getPlayerByIndex(landingPlayer);
                if (landingPlayerObj != null) {
                    if (landingPlayerObj.getNickname().equals(player.getNickname())) {
                        return "✅ You have landed at the station!";
                    } else {
                        return String.format("✅ %s has landed at the station!", landingPlayerObj.getNickname());
                    }
                }
            }

            if (currentTurn == -1) {
                return "✅ Station landing phase completed!";
            }

            if (currentTurn == playerIndex) {
                return "🚀 YOUR TURN: Choose to land at the station or pass!";
            } else {
                Player currentPlayerObj = getPlayerByIndex(currentTurn);
                if (currentPlayerObj != null) {
                    return String.format("⏳ WAITING: %s's turn to decide", currentPlayerObj.getNickname());
                }
            }
        } catch (Exception e) {
            return "🏭 Station docking available...";
        }

        return "";
    }

    private int renderStationLandingInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "🏭 Abandoned Station Landing:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sulla stazione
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
        currentY = renderPlayerLandingStatus(buffer, startX, currentY, maxY, player);

        // Coda giocatori - PERSISTENT DISPLAY
        if (currentY < maxY - 3) {
            currentY = renderPlayerQueue(buffer, startX, currentY, maxY);
        }

        return currentY + 1;
    }

    private int renderPlayerLandingStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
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

        if (card != null) {
            boolean canLand = availableAstronauts >= card.getNeededAstros();
            String eligibilityText = canLand ? "✅ ELIGIBLE to land" : "❌ NOT ENOUGH astronauts";
            String eligibilityColor = canLand ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, eligibilityText, eligibilityColor);

            // Show turn information persistently
            int playerIndex = getPlayerIndex(player);
            int currentTurn = gameSnapshot.getCurrentPlayerTurn();

            if (currentTurn == playerIndex) {
                buffer.writeString(startX + 4, currentY++, "🚀 YOUR TURN!", TUIRenderer.COLOR_BRIGHT_GREEN);
                if (canLand) {
                    buffer.writeString(startX + 4, currentY++, "• Use 'ready' to land at the station", TUIRenderer.COLOR_GREEN);
                    buffer.writeString(startX + 4, currentY++, "• Use 'pass' to skip this station", TUIRenderer.COLOR_YELLOW);
                } else {
                    buffer.writeString(startX + 4, currentY++, String.format("• Need %d more astronauts", card.getNeededAstros() - availableAstronauts), TUIRenderer.COLOR_RED);
                    buffer.writeString(startX + 4, currentY++, "• Use 'pass' to skip this station", TUIRenderer.COLOR_YELLOW);
                }
            } else {
                Player currentPlayerObj = getPlayerByIndex(currentTurn);
                if (currentPlayerObj != null) {
                    buffer.writeString(startX + 4, currentY++, String.format("⏳ %s's turn", currentPlayerObj.getNickname()), TUIRenderer.COLOR_YELLOW);
                }
                buffer.writeString(startX + 4, currentY++, "• Wait for your turn", TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        }

        return currentY + 1;
    }

    private int renderPlayerQueue(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5 || gameSnapshot == null) return currentY;

        List<Integer> queue = gameSnapshot.getEnoughAstroPlayers();
        if (queue == null || queue.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "🏁 All eligible players have decided", TUIRenderer.COLOR_BRIGHT_GREEN);
            return currentY;
        }

        buffer.writeString(startX + 2, currentY++, "📋 Landing Queue:", TUIRenderer.COLOR_CYAN);
        currentY++;

        int maxToShow = Math.min(queue.size(), Math.min(5, maxY - currentY - 2));

        for (int i = 0; i < maxToShow; i++) {
            int playerIndex = queue.get(i);
            Player queuePlayer = getPlayerByIndex(playerIndex);
            if (queuePlayer != null) {
                String playerName = queuePlayer.getNickname();
                String prefix = (i == 0) ? "→ " : "  ";
                String status = (i == 0) ? " (Current Turn)" : "";
                String color = (i == 0) ? TUIRenderer.COLOR_BRIGHT_YELLOW : TUIRenderer.COLOR_WHITE;

                buffer.writeString(startX + 4, currentY++, String.format("%s%d. %s%s", prefix, i + 1, playerName, status), color);
            }
        }

        if (queue.size() > maxToShow) {
            buffer.writeString(startX + 4, currentY++, String.format("  ... and %d more players", queue.size() - maxToShow), TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        return currentY;
    }

    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4 || gameSnapshot == null) return currentY;

        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText = "";
            switch (lastAction) {
                case "landAtStation":
                    actionText = String.format("%s landed at the station!", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "skipStation":
                    actionText = String.format("%s skipped the station", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    // Helper methods to get player information from game
    private int getPlayerIndex(Player player) {
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getNickname().equals(player.getNickname())) {
                return i;
            }
        }
        return -1;
    }

    private Player getPlayerByIndex(int index) {
        List<Player> players = game.getPlayers();
        if (index >= 0 && index < players.size()) {
            return players.get(index);
        }
        return null;
    }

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

    private String getColorCode(Color color) {
        if (color.equals(Color.RED)) return TUIRenderer.COLOR_RED;
        if (color.equals(Color.BLUE)) return TUIRenderer.COLOR_BLUE;
        if (color.equals(Color.GREEN)) return TUIRenderer.COLOR_GREEN;
        if (color.equals(Color.YELLOW)) return TUIRenderer.COLOR_YELLOW;
        if (color.equals(Color.MAGENTA)) return TUIRenderer.COLOR_PURPLE;
        if (color.equals(Color.CYAN)) return TUIRenderer.COLOR_CYAN;
        return TUIRenderer.COLOR_WHITE;
    }

    private AbandonedStation renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedStationCard();
        AbandonedStation tempCard = null;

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
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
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