package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Smugglers.DeclareCannonPowerState;
import org.example.States.Smugglers.SmugglersState;
import org.example.States.Smugglers.VictorySmugglersState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.AdventureCard.Smugglers;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class VictorySmugglersStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public VictorySmugglersStateTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public VictorySmugglersStateTUIView(Game game) {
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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = currentY;
        // Carta
        VictorySmugglersState victoryState = null;
        if (game != null && game.getCurrState() instanceof VictorySmugglersState) {
            victoryState = (VictorySmugglersState) game.getCurrState();
        }

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSmugglersCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        } else if (victoryState != null && victoryState.getCard() != null) {
            cardHeight = renderCardFromState(buffer, rightCol, ry, maxY, victoryState);
            ry += cardHeight;
        }
        // Comandi disponibili
        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Turn indicator
        if (victoryState != null) {
            Player currentPlayer = victoryState.getCurrentPlayerObject();
            if (currentPlayer != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + currentPlayer.getNickname() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        } else if (gameSnapshot != null && "VictorySmugglersState".equals(gameSnapshot.getStateName())) {
            // Multiplayer: use lastActionPlayer for turn indicator
            if (gameSnapshot.getLastActionPlayer() != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + gameSnapshot.getLastActionPlayer() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        }

        // Info di stato (statusMsg, cargo management)
        if (victoryState != null) {
            String statusMsg = getVictoryStatusMessage(victoryState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCargoManagement(buffer, rightCol, ry, maxY, victoryState, player);
        }
    }

    // Metodo helper per ottenere il messaggio di status
    private String getVictoryStatusMessage(VictorySmugglersState victoryState, Player player) {
        Player currentPlayer = victoryState.getCurrentPlayerObject();

        if (currentPlayer != null && currentPlayer.equals(player)) {
            List<Color> cargoToAdd = victoryState.getCargoToAdd();
            int lostDays = victoryState.getLostDays();
            return String.format("🏆 YOUR TURN: Add %d cargo(s) from smugglers! Lost days: %d",
                    cargoToAdd.size(), lostDays);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to collect smugglers' cargo...";
        }
        return "";
    }

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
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
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    public int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, VictorySmugglersState state){
        Smugglers card = state.getCard();
        if(card != null){
            SmugglersTUIView cardView = new SmugglersTUIView();
            String cardArt = cardView.renderCard(card);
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

    // Metodo per renderizzare la gestione dei cargo
    private int renderCargoManagement(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                      VictorySmugglersState victoryState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🏆 Smugglers' Cargo Collection:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Cargo da aggiungere
        List<Color> cargoToAdd = victoryState.getCargoToAdd();
        if (!cargoToAdd.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "📦 Cargo to Add:", TUIRenderer.COLOR_CYAN);
            String cargoList = cargoToAdd.stream()
                    .map(this::getColorName)
                    .collect(Collectors.joining(", "));
            buffer.writeString(startX + 4, currentY++, cargoList, TUIRenderer.COLOR_BRIGHT_GREEN);
            currentY++;
        } else {
            buffer.writeString(startX + 2, currentY++, "✅ All cargo collected!", TUIRenderer.COLOR_BRIGHT_GREEN);
            currentY++;
        }

        // Informazioni sui giorni persi
        int lostDays = victoryState.getLostDays();
        if (lostDays > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("⏰ Days Lost: %d", lostDays), TUIRenderer.COLOR_RED);
            currentY++;
        }

        // Cargo Holds disponibili
        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);
        if (!cargoHolds.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Cargo Holds:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < cargoHolds.size() && currentY < maxY; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point pos = cargoHolds.get(i).getValue();
                String specialNote = cargoHold.getSpecial() ? " (Special - can hold Red)" : "";
                String cargoInfo = String.format("  %d. CargoHold at (%d,%d)%s - %d/%d - Contents: %s",
                        i, pos.x, pos.y, specialNote, cargoHold.getCargo().size(), cargoHold.getSize(),
                        formatCargoHoldContents(cargoHold));
                buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No cargo holds available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Note sui tipi di cargo
        buffer.writeString(startX + 2, currentY++, "💡 Cargo Rules:", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, "• Red cargo can only be placed in Special cargo holds", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Other colors can be placed in any cargo hold", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Use 'remove cargo' to undo placements", TUIRenderer.COLOR_WHITE);

        return currentY + 1;
    }

    // Helper per formattare il contenuto di un cargo hold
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

    // Helper per ottenere il nome del colore
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.BLACK)) return "Black";
        return "Unknown";
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                add cargo <color> <cargohold_index> - Add smugglers' cargo to hold
                remove cargo <color> <cargohold_index> - Remove cargo from hold
                ready - Finish collecting cargo and accept day penalty
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏆 VICTORY SMUGGLERS - You won! 🏆";
    }
}
