package org.example.View.TUI.StateViews;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.*;
import org.example.*;
import org.example.States.Smugglers.*;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.AdventureCard.Smugglers;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class DefeatSmugglersStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DefeatSmugglersStateTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    // Metodo per aggiornare lo snapshot generale (per compatibilità)
    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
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

        DefeatSmugglersState defeatState = null;
        if (game != null && game.getCurrState() instanceof DefeatSmugglersState) {
            defeatState = (DefeatSmugglersState) game.getCurrState();
        }

        if (defeatState != null) {
            String statusMsg = getDefeatStatusMessage(defeatState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(startX, currentY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                currentY++; // Spazio extra
            }
        }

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
            DefeatSmugglersState state = (DefeatSmugglersState) game.getCurrState();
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

        // Informazioni sui cargo e batterie se è il turno del giocatore
        if (defeatState != null && defeatState.isPlayerTurn(player)) {
            currentY = renderCargoAndBatteryManagement(buffer, startX, currentY, maxY, defeatState, player);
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
    private String getDefeatStatusMessage(DefeatSmugglersState defeatState, Player player) {
        Player currentPlayer = defeatState.getCurrentPlayerObject();

        if (currentPlayer != null && currentPlayer.equals(player)) {
            int cargoToRemove = defeatState.getCargoToRemove().size();
            int batteriesToRemove = defeatState.getBatteriesToRemove();
            return String.format("🎯 YOUR TURN: Remove %d cargo(s) and %d battery unit(s) as victory spoils!",
                    cargoToRemove, batteriesToRemove);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to manage their victory rewards...";
        }
        return "";
    }

    // Metodo per renderizzare la gestione di cargo e batterie
    private int renderCargoAndBatteryManagement(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                                DefeatSmugglersState defeatState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🎁 Victory Spoils Management:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Cargo da rimuovere
        List<Color> cargoToRemove = defeatState.getCargoToRemove();
        List<Color> removedCargos = defeatState.getRemovedCargos();

        if (!cargoToRemove.isEmpty() || !removedCargos.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "📦 Cargo Management:", TUIRenderer.COLOR_CYAN);

            if (!cargoToRemove.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "Cargo to remove:", TUIRenderer.COLOR_RED);
                String cargoList = cargoToRemove.stream()
                        .map(this::getColorName)
                        .collect(Collectors.joining(", "));
                buffer.writeString(startX + 6, currentY++, cargoList, TUIRenderer.COLOR_WHITE);
            }

            if (!removedCargos.isEmpty()) {
                buffer.writeString(startX + 4, currentY++, "Cargo temporarily removed:", TUIRenderer.COLOR_YELLOW);
                String removedList = removedCargos.stream()
                        .map(this::getColorName)
                        .collect(Collectors.joining(", "));
                buffer.writeString(startX + 6, currentY++, removedList, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        // Informazioni sulle batterie
        int batteriesToRemove = defeatState.getBatteriesToRemove();
        int removedBatteries = defeatState.getRemovedBatteries();

        buffer.writeString(startX + 2, currentY++, "🔋 Battery Management:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, String.format("Batteries to remove: %d", batteriesToRemove),
                batteriesToRemove > 0 ? TUIRenderer.COLOR_RED : TUIRenderer.COLOR_GREEN);
        buffer.writeString(startX + 4, currentY++, String.format("Batteries removed: %d", removedBatteries), TUIRenderer.COLOR_WHITE);
        currentY++;

        // Cargo Holds disponibili
        List<MutablePair<Component, Point>> cargoHolds = player.getShip().getComponentType(CargoHold.class);
        if (!cargoHolds.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Cargo Holds:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < cargoHolds.size() && currentY < maxY; i++) {
                CargoHold cargoHold = (CargoHold) cargoHolds.get(i).getKey();
                Point pos = cargoHolds.get(i).getValue();
                String cargoInfo = String.format("  %d. CargoHold at (%d,%d) - Contents: %s",
                        i, pos.x, pos.y, formatCargoHoldContents(cargoHold));
                buffer.writeString(startX + 4, currentY++, cargoInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No cargo holds available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Batterie disponibili
        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        if (!batteries.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Batteries:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < batteries.size() && currentY < maxY; i++) {
                BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                Point pos = batteries.get(i).getValue();
                String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d/%d",
                        i, pos.x, pos.y, battery.getAvailability(), battery.getCapacity());
                buffer.writeString(startX + 4, currentY++, batteryInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No batteries available", TUIRenderer.COLOR_RED);
        }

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
                remove cargo <color> <cargohold_index> - Remove cargo from hold
                add cargo <color> <cargohold_index> - Add cargo back to hold
                remove battery <battery_index> - Remove battery unit
                add battery <battery_index> - Restore battery unit
                ready - Confirm spoils distribution
                """;
    }

    @Override
    public String getStateTitle() {
        return "🎯 DEFEAT SMUGGLERS - Victory rewards! 🎯";
    }
}
