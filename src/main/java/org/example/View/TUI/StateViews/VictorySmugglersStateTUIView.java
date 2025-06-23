package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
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

        // Titolo
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Ottieni lo stato VictorySmugglersState dal game
        VictorySmugglersState victoryState = null;
        if (game != null && game.getCurrState() instanceof VictorySmugglersState) {
            victoryState = (VictorySmugglersState) game.getCurrState();
        }

        // Status della vittoria e cargo da aggiungere
        if (victoryState != null) {
            String statusMsg = getVictoryStatusMessage(victoryState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(startX, currentY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                currentY++; // Spazio extra
            }
        }

        // Calcola la posizione per la carta (metà destra in alto)
        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

        // Renderizza la carta Smugglers se disponibile
        if (gameSnapshot != null && gameSnapshot.getSmugglersCard() != null) {
            AdventureCardData cardData = gameSnapshot.getSmugglersCard();
            if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
                Smugglers tempCard = new Smugglers(
                        cardData.getLostCargo() != null ? cardData.getLostCargo() : 0,
                        cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                        cardData.getCargo() != null ? cardData.getCargo() : new ArrayList<>(),
                        cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                        cardData.getId(),
                        cardData.getLevel()
                );
                SmugglersTUIView cardView = new SmugglersTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof SmugglersState) {
            VictorySmugglersState state = (VictorySmugglersState) game.getCurrState();
            Smugglers card = state.getCard();
            if (card != null) {
                SmugglersTUIView cardView = new SmugglersTUIView();
                String cardArt = cardView.renderCard(card);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        }

        // Nave del giocatore
        if (currentY < maxY) {
            buffer.writeString(startX, currentY++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
            ShipTUIView playerShipView = new ShipTUIView(player.getShip());
            String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
            for (String line : playerShipArt) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        // Informazioni sui cargo da aggiungere e cargo holds se è il turno del giocatore
        if (victoryState != null && victoryState.isPlayerTurn(player)) {
            currentY = renderCargoManagement(buffer, startX, currentY, maxY, victoryState, player);
        }

        // Navi Nemiche
        if (currentY < maxY && game != null) {
            buffer.writeString(startX, currentY++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
            List<Player> enemies = game.getPlayers().stream()
                    .filter(p -> !p.getNickname().equals(player.getNickname()))
                    .collect(Collectors.toList());

            for (Player enemy : enemies) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
                ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
                String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (currentY >= maxY) break;
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
                currentY++;
            }
        }

        // Comandi
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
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