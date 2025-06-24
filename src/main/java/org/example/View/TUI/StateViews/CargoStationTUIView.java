package org.example.View.TUI.StateViews;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.AbandonedStation.CargoStation;
import org.example.View.TUI.AdventureCardViews.AbandonedStationTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class CargoStationTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public CargoStationTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        CargoStation cargoState = null;
        if(game != null && game.getCurrState() instanceof CargoStation)
            cargoState = (CargoStation) game.getCurrState();

        // Carta Abandoned Station
        if (gameSnapshot != null && gameSnapshot.getAbandonedStationCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        else if (cargoState != null && cargoState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, cargoState.getCard());
            ry += 12;
        }
        ry++;

        // Comandi disponibili
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        if (cargoState != null) {
            String statusMsg = getCargoManagementStatusMessage(cargoState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCargoManagementInfo(buffer, rightCol, ry, maxY, cargoState, player);
        }
    }

    private String getCargoManagementStatusMessage(CargoStation cargoState, Player player) {
        try {
            if (cargoState.isPlayerTurn(player)) {
                return "🚀 YOUR TURN: Manage your cargo holds!";
            } else {
                Player currentPlayer = cargoState.getCurrentPlayerObject();
                String currentPlayerName = currentPlayer != null ? currentPlayer.getNickname() : "Unknown";
                return String.format("⏳ WAITING: %s is managing cargo", currentPlayerName);
            }
        } catch (Exception e) {
            return "🏭 Cargo management in progress...";
        }
    }

    private int renderCargoManagementInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, CargoStation cargoState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "📦 Cargo Management:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sulla stazione
        AbandonedStation card = cargoState.getCard();
        if (card != null) {
            buffer.writeString(startX + 2, currentY++, "📋 Station Info:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, String.format("Days Lost when finished: %d", card.getLostDays()), TUIRenderer.COLOR_WHITE);
            currentY++;
        }

        // Cargo disponibili dalla stazione
        currentY = renderAvailableCargos(buffer, startX, currentY, maxY, cargoState);

        // Cargo holds del giocatore
        if (currentY < maxY - 8) {
            currentY = renderPlayerCargoHolds(buffer, startX, currentY, maxY, player);
        }

        // Istruzioni per il giocatore
        if (cargoState.isPlayerTurn(player) && currentY < maxY - 3) {
            currentY = renderCargoInstructions(buffer, startX, currentY, maxY);
        }

        return currentY;
    }

    private int renderAvailableCargos(TUIScreenBuffer buffer, int startX, int currentY, int maxY, CargoStation cargoState) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "🎁 Available Cargos from Station:", TUIRenderer.COLOR_CYAN);

        List<Color> availableCargos = cargoState.getAvailableCargos();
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

                // Mostra contenuto cargo hold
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
