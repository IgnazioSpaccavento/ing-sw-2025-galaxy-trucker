package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Slavers.SlaversState;
import org.example.States.Slavers.DeclareCannonPowerState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SlaversTUIView;
import org.example.AdventureCard.Slavers;
import org.example.Components.BatteryComponent;
import org.example.Components.DoubleCannon;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DeclareCannonPowerStateSlaversTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStateSlaversTUIView() {
        this.game = null;
        this.gameSnapshot = null;
    }

    public DeclareCannonPowerStateSlaversTUIView(Game game) {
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

        // Ottieni lo stato DeclareCannonPowerState dal game
        DeclareCannonPowerState cannonState = null;
        if (game != null && game.getCurrState() instanceof DeclareCannonPowerState) {
            cannonState = (DeclareCannonPowerState) game.getCurrState();
        }

        // Status della battaglia (aggiungiamo solo una riga di status)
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

        // Renderizza la carta Slavers se disponibile
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            AdventureCardData cardData = gameSnapshot.getSlaversCard();
            if (cardData != null && "Slavers".equals(cardData.getCardType())) {
                Slavers tempCard = new Slavers(
                        cardData.getNumLostAstronauts() != null ? cardData.getNumLostAstronauts() : 0,
                        cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                        cardData.getCredit() != null ? cardData.getCredit() : 0,
                        cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                        cardData.getId(),
                        cardData.getLevel()
                );
                SlaversTUIView cardView = new SlaversTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof SlaversState) {
            DeclareCannonPowerState state = (DeclareCannonPowerState) game.getCurrState();
            Slavers card = state.getCard();
            if (card != null) {
                SlaversTUIView cardView = new SlaversTUIView();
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
            int enemyPower = cannonState.getCannonPowerEnemy();
            return String.format("🎯 YOUR TURN: Select cannons and batteries! Current power: %.1f vs Enemy: %d",
                    currentPower, enemyPower);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to declare cannon power...";
        }
        return "";
    }

    // Metodo per renderizzare i dettagli del cannon power
    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                         DeclareCannonPowerState cannonState, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "🔫 Cannon Power vs Slavers:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Potere del nemico vs giocatore
        int enemyPower = cannonState.getCannonPowerEnemy();
        double currentPower = cannonState.getCannonPower();

        buffer.writeString(startX + 2, currentY++, String.format("⚔️ Slavers Cannon Power: %d", enemyPower), TUIRenderer.COLOR_RED);
        buffer.writeString(startX + 2, currentY++, String.format("🎯 Your Current Power: %.1f", currentPower),
                currentPower >= enemyPower ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW);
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

        // Battaglia info
        currentY++;
        buffer.writeString(startX + 2, currentY++, "⚡ Battle Outcome:", TUIRenderer.COLOR_YELLOW);
        if (currentPower > enemyPower) {
            buffer.writeString(startX + 4, currentY++, "🏆 Currently WINNING! You'll defeat the slavers!", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else if (currentPower < enemyPower) {
            buffer.writeString(startX + 4, currentY++, "💀 Currently LOSING! You'll be defeated by slavers!", TUIRenderer.COLOR_BRIGHT_RED);
        } else {
            buffer.writeString(startX + 4, currentY++, "⚖️ Currently TIED! Next player will decide!", TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose battery <battery_index> - Select/deselect battery for cannon power
                declare cannon <cannon_index> - Select/deselect double cannon
                ready - Confirm cannon power and fight slavers
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SLAVERS CANNON POWER - Declare your strength! 🔫";
    }
}