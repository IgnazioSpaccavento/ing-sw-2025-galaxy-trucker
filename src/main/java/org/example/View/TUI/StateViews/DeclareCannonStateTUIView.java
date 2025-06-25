package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.CombatZone.DeclareCannonState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.CombatZoneTUIView;
import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;

import java.awt.Point;
import java.util.List;

public class DeclareCannonStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonStateTUIView(Game game) {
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

        // --- TURNO E STATO ---
        String currentPlayerNick = gameSnapshot != null && gameSnapshot.getRanking() != null && gameSnapshot.getCurrentPlayerIndex() >= 0 && gameSnapshot.getCurrentPlayerIndex() < gameSnapshot.getRanking().size() ? gameSnapshot.getRanking().get(gameSnapshot.getCurrentPlayerIndex()).getKey().getNickname() : null;
        int myIndex = -1;
        if (gameSnapshot != null && gameSnapshot.getRanking() != null) {
            for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                if (gameSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    myIndex = i;
                    break;
                }
            }
        }
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        if (currentPlayerNick != null) {
            buffer.writeString(rightCol, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            ry++;
        }
        // Mostra dettagli SOLO se è il tuo turno
        if (gameSnapshot != null && myIndex == gameSnapshot.getCurrentPlayerIndex()) {
            buffer.writeString(rightCol, ry++, "It's your turn to declare cannon power in the Combat Zone!", TUIRenderer.COLOR_BRIGHT_CYAN);
            // Qui puoi aggiungere dettagli su cannoni, batterie, potenza, ecc. come nelle altre view
        } else {
            buffer.writeString(rightCol, ry++, "Waiting for " + (currentPlayerNick != null ? currentPlayerNick : "player") + " to declare cannon power...", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        // Carta Combat Zone
        if (gameSnapshot != null && gameSnapshot.getCombatZoneCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        else if (game.getCurrState() instanceof DeclareCannonState && ((DeclareCannonState) game.getCurrState()).getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, ((DeclareCannonState) game.getCurrState()).getCard());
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

        // State information
        if (game.getCurrState() instanceof DeclareCannonState) {
            // Status message
            String statusMsg = getStatusMessage((DeclareCannonState) game.getCurrState(), player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }

            // Cannon power details
            ry = renderCannonPowerDetails(buffer, rightCol, ry, maxY, (DeclareCannonState) game.getCurrState(), player);
        } else if (gameSnapshot != null) {
            // Verify we're in the correct state
            if (!"DeclareCannonState".equals(gameSnapshot.getStateName())) {
                buffer.writeString(rightCol, ry++, "⚠️ Wrong state: " + gameSnapshot.getStateName(), TUIRenderer.COLOR_RED);
                ry++;
                return;
            }

            // Show basic info from snapshot
            buffer.writeString(rightCol, ry++, "🎯 Combat Zone Active", TUIRenderer.COLOR_BRIGHT_YELLOW);
            ry++;

            if (gameSnapshot.getLastActionPlayer() != null) {
                buffer.writeString(rightCol, ry++, "Last action: " + gameSnapshot.getLastActionPlayer(), TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }

            // Mostra dettagli zona e giocatori pronti
            buffer.writeString(rightCol, ry++, String.format("Current Zone: %d", gameSnapshot.getCurrentZone()), TUIRenderer.COLOR_BRIGHT_CYAN);
            if (gameSnapshot.getReadyPlayers() != null && !gameSnapshot.getReadyPlayers().isEmpty()) {
                buffer.writeString(rightCol, ry++, "Ready Players:", TUIRenderer.COLOR_BRIGHT_GREEN);
                for (String nick : gameSnapshot.getReadyPlayers()) {
                    buffer.writeString(rightCol + 2, ry++, nick, TUIRenderer.COLOR_GREEN);
                }
            }
            if (gameSnapshot.getPlayerCannonPowers() != null && !gameSnapshot.getPlayerCannonPowers().isEmpty()) {
                buffer.writeString(rightCol, ry++, "Cannon Power per Player:", TUIRenderer.COLOR_BRIGHT_YELLOW);
                for (java.util.Map.Entry<String, Double> entry : gameSnapshot.getPlayerCannonPowers().entrySet()) {
                    buffer.writeString(rightCol + 2, ry++, entry.getKey() + ": " + entry.getValue(), TUIRenderer.COLOR_YELLOW);
                }
            }
            ry++;
        }
    }

    private String getStatusMessage(DeclareCannonState cannonState, Player player) {
        try {
            if (cannonState.isPlayerReady(player)) {
                return "✅ YOU ARE READY! Waiting for other players...";
            } else {
                return "🔫 YOUR TURN: Declare your cannon configuration!";
            }
        } catch (Exception e) {
            return "🔫 Cannon declaration in progress...";
        }
    }

    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DeclareCannonState cannonState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "⚔️ Combat Preparation:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sulla zona di combattimento
        buffer.writeString(startX + 2, currentY++, "📋 Combat Zone Info:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, String.format("Current Zone: %d", cannonState.getCurrentZone()), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, String.format("Ready Players: %d/%d", cannonState.getTotalPlayersReady(), cannonState.getTotalPlayers()), TUIRenderer.COLOR_WHITE);
        currentY++;

        // Stato del giocatore corrente
        currentY = renderPlayerCannonStatus(buffer, startX, currentY, maxY, cannonState, player);

        // Lista componenti disponibili
        if (cannonState.canPlayerAct(player) && currentY < maxY - 8) {
            currentY = renderAvailableComponents(buffer, startX, currentY, maxY, player);
        }

        // Stato degli altri giocatori
        if (currentY < maxY - 5) {
            currentY = renderOtherPlayersStatus(buffer, startX, currentY, maxY, cannonState, player);
        }

        return currentY;
    }

    private int renderPlayerCannonStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DeclareCannonState cannonState, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "🔫 Your Cannon Configuration:", TUIRenderer.COLOR_CYAN);

        // Potenza attuale
        double currentPower = cannonState.getPlayerPower(player);
        String powerColor = currentPower > 0 ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
        buffer.writeString(startX + 4, currentY++, String.format("Current Power: %.1f", currentPower), powerColor);

        // Cannoni selezionati
        List<DoubleCannon> selectedCannons = cannonState.getPlayerCannons(player);
        buffer.writeString(startX + 4, currentY++, String.format("Selected Double Cannons: %d", selectedCannons.size()), TUIRenderer.COLOR_WHITE);
        for (DoubleCannon cannon : selectedCannons) {
            if (currentY >= maxY - 3) break;
            String powerBonus = cannon.getFront() == ConnectionType.FUNCTION ? "(+2 power)" : "(+1 power)";
            buffer.writeString(startX + 6, currentY++, String.format("• %s %s", cannon.getClass().getSimpleName(), powerBonus), TUIRenderer.COLOR_GREEN);
        }

        // Batterie selezionate
        List<MutablePair<BatteryComponent, Integer>> selectedBatteries = cannonState.getPlayerBatteries(player);
        int totalBatteries = selectedBatteries.stream().mapToInt(pair -> pair.getValue()).sum();
        buffer.writeString(startX + 4, currentY++, String.format("Selected Batteries: %d", totalBatteries), TUIRenderer.COLOR_WHITE);
        for (MutablePair<BatteryComponent, Integer> batteryPair : selectedBatteries) {
            if (currentY >= maxY - 3) break;
            BatteryComponent battery = batteryPair.getKey();
            int count = batteryPair.getValue();
            if (count > 0) {
                buffer.writeString(startX + 6, currentY++, String.format("• %s: %d/%d batteries",
                        battery.getClass().getSimpleName(), count, battery.getAvailability()), TUIRenderer.COLOR_YELLOW);
            }
        }

        // Status di bilanciamento
        if (!cannonState.isPlayerReady(player)) {
            boolean balanced = selectedCannons.size() == totalBatteries;
            String balanceMsg = balanced ? "✅ Cannons and batteries balanced" : "❌ Need equal cannons and batteries";
            String balanceColor = balanced ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_BRIGHT_RED;
            buffer.writeString(startX + 4, currentY++, balanceMsg, balanceColor);
        } else {
            buffer.writeString(startX + 4, currentY++, "✅ Configuration locked in!", TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        return currentY + 1;
    }

    private int renderAvailableComponents(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "⚙️ Available Components:", TUIRenderer.COLOR_CYAN);

        // Double Cannons disponibili
        List<MutablePair<Component, Point>> doubleCannons = player.getShip().getComponentType(DoubleCannon.class);
        if (!doubleCannons.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "Double Cannons:", TUIRenderer.COLOR_WHITE);
            for (int i = 0; i < doubleCannons.size() && currentY < maxY - 3; i++) {
                DoubleCannon cannon = (DoubleCannon) doubleCannons.get(i).getKey();
                Point pos = doubleCannons.get(i).getValue();
                String powerInfo = cannon.getFront() == ConnectionType.FUNCTION ? " (Functional: +2)" : " (Normal: +1)";
                buffer.writeString(startX + 6, currentY++, String.format("• %s at (%d,%d)%s",
                        cannon.getClass().getSimpleName(), pos.x, pos.y, powerInfo), TUIRenderer.COLOR_GREEN);
            }
        } else {
            buffer.writeString(startX + 4, currentY++, "• No Double Cannons available", TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        // Battery Components disponibili
        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        if (!batteries.isEmpty() && currentY < maxY - 3) {
            buffer.writeString(startX + 4, currentY++, "Battery Components:", TUIRenderer.COLOR_WHITE);
            for (int i = 0; i < batteries.size() && currentY < maxY - 2; i++) {
                BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                Point pos = batteries.get(i).getValue();
                buffer.writeString(startX + 6, currentY++, String.format("• %s at (%d,%d) - %d available",
                        battery.getClass().getSimpleName(), pos.x, pos.y, battery.getAvailability()), TUIRenderer.COLOR_YELLOW);
            }
        }

        return currentY + 1;
    }

    private int renderOtherPlayersStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DeclareCannonState cannonState, Player currentPlayer) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "👥 Other Players:", TUIRenderer.COLOR_CYAN);

        List<Player> otherPlayers = game.getPlayers().stream()
                .filter(p -> !p.equals(currentPlayer))
                .collect(java.util.stream.Collectors.toList());

        for (Player player : otherPlayers) {
            if (currentY >= maxY - 2) break;

            boolean isReady = cannonState.isPlayerReady(player);
            double power = cannonState.getPlayerPower(player);

            String statusIcon = isReady ? "✅" : "⏳";
            String statusColor = isReady ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

            buffer.writeString(startX + 4, currentY++, String.format("%s %s - Power: %.1f %s",
                    statusIcon, player.getNickname(), power, isReady ? "(Ready)" : "(Preparing)"), statusColor);
        }

        return currentY + 1;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getCombatZoneCard();
        if (cardData != null && "CombatZone".equals(cardData.getCardType())) {
            // Render basic combat zone info since we can't recreate the full card
            buffer.writeString(cardStartX, cardStartY, "⚔️ COMBAT ZONE CARD ⚔️", TUIRenderer.COLOR_BRIGHT_RED);
            buffer.writeString(cardStartX, cardStartY + 1, "Prepare for battle!", TUIRenderer.COLOR_WHITE);
            // Add more card details if available in cardData
        }
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, CombatZone card) {
        if(card != null){
            try {
                CombatZoneTUIView cardView = new CombatZoneTUIView();
                String cardArt = cardView.renderCard(card);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_RED);
                }
            } catch (Exception e) {
                buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone Card", TUIRenderer.COLOR_BRIGHT_RED);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "⚔️ Combat Zone Card", TUIRenderer.COLOR_BRIGHT_RED);
        }
    }

    public String renderAvailableCommands() {
        return """
                choose battery <row> <col>          - Select/deselect battery for cannon
                declare double cannon <row> <col>   - Select/deselect double cannon
                ready                               - Finish
                quit                                - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 DECLARE CANNON 🔫";
    }}
