package org.example.View.TUI.StateViews;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class CargoStationTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private AbandonedStation card;

    public CargoStationTUIView(Game game) {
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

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

        if (gameSnapshot != null) {
            String statusMsg = getCargoManagementStatusMessage(player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCargoManagementInfo(buffer, rightCol, ry, maxY, player);

            ry = renderRecentActions(buffer, rightCol, ry, maxY);
        }
    }

    private String getCargoManagementStatusMessage(Player player) {
        if (gameSnapshot == null) return "🏭 Cargo management in progress...";

        try {
            int landingPlayer = gameSnapshot.getLandingPlayer();
            if (landingPlayer == -1) return "";

            Player currentPlayer = gameSnapshot.getCurrentPlayer();
            if (currentPlayer != null) {
                if (currentPlayer.getNickname().equals(player.getNickname())) {
                    return "🚀 YOUR TURN: Manage your cargo holds!";
                } else {
                    return String.format("⏳ WAITING: %s is managing cargo", currentPlayer.getNickname());
                }
            }
        } catch (Exception e) {
            // fallback
        }
        return "🏭 Cargo management in progress...";
    }

    private int renderCargoManagementInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "📦 Cargo Management:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        if (card != null) {
            buffer.writeString(startX + 2, currentY++, "📋 Station Info:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, String.format("Days Lost when finished: %d", card.getLostDays()), TUIRenderer.COLOR_WHITE);
            currentY++;
        }

        currentY = renderAvailableCargos(buffer, startX, currentY, maxY);

        if (currentY < maxY - 8) {
            currentY = renderPlayerCargoHolds(buffer, startX, currentY, maxY, player);
        }

        int landingPlayer = gameSnapshot != null ? gameSnapshot.getLandingPlayer() : -1;
        Player currentPlayer = gameSnapshot != null ? gameSnapshot.getCurrentPlayer() : null;
        if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname()) && currentY < maxY - 3) {
            currentY = renderCargoInstructions(buffer, startX, currentY, maxY);
        }

        return currentY;
    }

    private int renderAvailableCargos(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "🎁 Available Cargos from Station:", TUIRenderer.COLOR_CYAN);

        List<Color> availableCargos = gameSnapshot != null ? gameSnapshot.getAvailableCargos() : null;
        if (availableCargos == null || availableCargos.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No more cargos available", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (Color cargo : availableCargos) {
                if (currentY >= maxY - 3) break;
                String cargoName = getColorName(cargo);
                String cargoColor = getColorCode(cargo);
                buffer.writeString(startX + 4, currentY++, String.format("• %s", cargoName), cargoColor);
            }
        }
        currentY++;

        return currentY;
    }

    private int renderPlayerCargoHolds(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "📦 Your Cargo Holds:", TUIRenderer.COLOR_CYAN);

        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);
        if (cargoHolds.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cargo holds on your ship", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < cargoHolds.size() && currentY < maxY - 3; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point position = cargoHolds.get(i).getValue();

                String specialText = cargoHold.getSpecial() ? " (Special - can hold RED)" : "";
                buffer.writeString(startX + 4, currentY++,
                        String.format("Cargo Hold %d at (%d,%d)%s:", i + 1, position.x, position.y, specialText),
                        TUIRenderer.COLOR_WHITE);

                String cargoContent = renderCargoHoldContent(cargoHold);
                buffer.writeString(startX + 6, currentY++, cargoContent, TUIRenderer.COLOR_BRIGHT_WHITE);
            }
        }
        currentY++;

        return currentY;
    }

    private String renderCargoHoldContent(CargoHold cargoHold) {
        if (cargoHold.getCargo().isEmpty()) {
            return String.format("Empty (0/%d)", cargoHold.getSize());
        }

        StringBuilder content = new StringBuilder();
        content.append("Contains: ");
        for (int i = 0; i < cargoHold.getCargo().size(); i++) {
            if (i > 0) content.append(", ");
            content.append(getColorName(cargoHold.getCargo().get(i)));
        }
        content.append(String.format(" (%d/%d)", cargoHold.getCargo().size(), cargoHold.getSize()));

        return content.toString();
    }

    private int renderCargoInstructions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "📝 Instructions:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, "• Use 'add cargo <color> <hold_index>' to add cargo", TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, "• Use 'remove cargo <color> <hold_index>' to remove cargo", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, "• Use 'ready' when finished managing cargo", TUIRenderer.COLOR_BRIGHT_GREEN);
        buffer.writeString(startX + 4, currentY++, "• RED cargo can only be stored in special holds", TUIRenderer.COLOR_RED);

        return currentY + 1;
    }

    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4 || gameSnapshot == null) return currentY;

        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText = "";
            switch (lastAction) {
                case "addCargo":
                    actionText = String.format("%s added cargo to hold", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "removeCargo":
                    actionText = String.format("%s removed cargo from hold", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
                    break;
                case "finishCargoManagement":
                    actionText = String.format("%s finished cargo management!", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    private int getPlayerIndex(Player player) {
        if (game == null || game.getPlayers() == null) return -1;
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getNickname().equals(player.getNickname())) {
                return i;
            }
        }
        return -1;
    }

    private Player getPlayerByIndex(int index) {
        if (game == null || game.getPlayers() == null) return null;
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
                ready - Finish cargo management and proceed
                add cargo <color> <hold_index> - Add cargo to hold
                remove cargo <color> <hold_index> - Remove cargo from hold
                """;
    }

    @Override
    public String getStateTitle() {
        return "📦 CARGO STATION - Manage your cargo holds! 📦";
    }
}