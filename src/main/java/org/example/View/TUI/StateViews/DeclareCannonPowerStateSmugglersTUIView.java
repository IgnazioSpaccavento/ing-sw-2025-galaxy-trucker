package org.example.View.TUI.StateViews;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.*;
import org.example.Network.DTO.*;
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

public class DeclareCannonPowerStateSmugglersTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStateSmugglersTUIView(Game game) {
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

        DeclareCannonPowerState cannonState = null;
        if (game != null && game.getCurrState() instanceof DeclareCannonPowerState) {
            cannonState = (DeclareCannonPowerState) game.getCurrState();
        }

        if (cannonState != null) {
            String statusMsg = getCannonPowerStatusMessage(cannonState, player);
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
            DeclareCannonPowerState state = (DeclareCannonPowerState) game.getCurrState();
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

        // Informazioni sui cannoni e batterie selezionate
        if (cannonState != null && cannonState.isPlayerTurn(player)) {
            currentY = renderCannonPowerDetails(buffer, startX, currentY, maxY, cannonState, player);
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

    // Metodo helper per ottenere una singola riga di status
    private String getCannonPowerStatusMessage(DeclareCannonPowerState cannonState, Player player) {
        Player currentPlayer = cannonState.getCurrentPlayerObject();

        if (currentPlayer != null && currentPlayer.equals(player)) {
            double currentPower = cannonState.getCannonPower();
            return String.format("🎯 YOUR TURN: Select cannons and batteries! Current power: %.1f", currentPower);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to declare cannon power...";
        }
        return "";
    }

    // Metodo per renderizzare i dettagli del cannon power
    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DeclareCannonPowerState cannonState, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "🔫 Cannon Power Configuration:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sui cannoni disponibili
        List<MutablePair<Component, Point>> cannons = player.getShip().getComponentType(DoubleCannon.class);
        if (!cannons.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Double Cannons:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < cannons.size() && currentY < maxY; i++) {
                DoubleCannon cannon = (DoubleCannon) cannons.get(i).getKey();
                Point pos = cannons.get(i).getValue();
                String cannonInfo = String.format("  %d. Cannon at (%d,%d) - Power: %s",
                        i, pos.x, pos.y, cannon.getFront() == org.example.EnumerationType.ConnectionType.FUNCTION ? "2" : "1");
                buffer.writeString(startX + 4, currentY++, cannonInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No double cannons available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Informazioni sulle batterie disponibili
        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        if (!batteries.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "Available Batteries:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < batteries.size() && currentY < maxY; i++) {
                BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                Point pos = batteries.get(i).getValue();
                String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d",
                        i, pos.x, pos.y, battery.getAvailability());
                buffer.writeString(startX + 4, currentY++, batteryInfo, TUIRenderer.COLOR_WHITE);
            }
        } else {
            buffer.writeString(startX + 2, currentY++, "No batteries available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Informazioni sul potere attuale
        double currentPower = cannonState.getCannonPower();
        buffer.writeString(startX + 2, currentY++, String.format("Current Cannon Power: %.1f", currentPower), TUIRenderer.COLOR_BRIGHT_GREEN);

        // Potere dei cannoni singoli
        double singleCannonPower = player.getShip().getSingleCannonStrength();
        if (singleCannonPower > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Single Cannons Power: %d", singleCannonPower), TUIRenderer.COLOR_GREEN);
        }

        // Bonus alieno viola
        int purpleAlien = player.getShip().getPurpleAlien();
        if (purpleAlien > 0 && currentPower > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Purple Alien Bonus: +%d", purpleAlien), TUIRenderer.COLOR_PURPLE);
        }

        return currentY + 1;
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SMUGGLERS CANNON POWER - Declare your strength! 🔫";
    }
}
