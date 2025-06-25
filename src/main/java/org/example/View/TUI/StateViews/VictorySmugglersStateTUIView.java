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

public class VictorySmugglersStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private Smugglers card;

    public VictorySmugglersStateTUIView() {
        // Costruttore senza parametri
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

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
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();
                
                // Non mostrare la nave del giocatore corrente
                if (nickname.equals(player.getNickname())) {
                    continue;
                }
                
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, leftCol, y, maxY, nickname, playerData);
                y += 4; // Spazio per la nave nemica
            }
        }

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot.getSmugglersCard() != null) {
            this.card = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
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

        ry = renderVictoryStatusMessage(buffer, rightCol, ry, maxY, player);
        ry = renderCargoCollectionInfo(buffer, rightCol, ry, maxY, player);
        ry = renderRecentActions(buffer, rightCol, ry, maxY);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;
        
        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    private Smugglers renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getSmugglersCard();
        Smugglers tempCard = null;

        if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
            tempCard = new Smugglers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getCargos() != null ? cardData.getCargos() : new ArrayList<>(),
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );

            SmugglersTUIView cardView = new SmugglersTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
    }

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

    private int renderCargoRules(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "💡 Cargo Rules:", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, "• Red cargo requires Special cargo holds", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Other colors fit in any cargo hold", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Use 'remove cargo' to undo placements", TUIRenderer.COLOR_WHITE);

        return currentY + 1;
    }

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

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        return "Unknown";
    }

    public String renderAvailableCommands() {
        return """
                add cargo <color> <row>           - Add smugglers' cargo to hold
                remove cargo <color> <row> <col>  - Remove cargo from hold
                ready                             - Finish
                quit                              - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏆 VICTORY SMUGGLERS 🏆";
    }
}