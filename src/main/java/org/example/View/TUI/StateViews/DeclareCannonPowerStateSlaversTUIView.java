package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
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
import java.util.List;
import java.util.ArrayList;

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

        // Colonna sinistra:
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

        // Colonna destra:
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        DeclareCannonPowerState declareState = null;
        if(game != null && game.getCurrState() instanceof org.example.States.Slavers.DeclareCannonPowerState)
            declareState = (org.example.States.Slavers.DeclareCannonPowerState) game.getCurrState();

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        else if (declareState != null && declareState.getCard() != null) {
            cardHeight = renderCardFromState(buffer, rightCol, ry, maxY, declareState);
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
        if (declareState != null) {
            Player currentPlayer = declareState.getCurrentPlayerObject();
            if (currentPlayer != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + currentPlayer.getNickname() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        }

        // Debug info
        buffer.writeString(rightCol, ry++, "DEBUG: declareState is " + (declareState != null ? "NOT NULL" : "NULL"), TUIRenderer.COLOR_RED);
        if (declareState != null) {
            buffer.writeString(rightCol, ry++, "DEBUG: Current player is " + (declareState.getCurrentPlayerObject() != null ? declareState.getCurrentPlayerObject().getNickname() : "NULL"), TUIRenderer.COLOR_RED);
        }
        ry++;

        // State info:
        if (declareState != null) {
            String statusMsg = getCannonPowerStatusMessage(declareState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCannonPowerDetails(buffer, rightCol, ry, maxY, declareState, player);
        } else if (gameSnapshot != null) {
            // Try to create a temporary state object from snapshot
            try {
                buffer.writeString(rightCol, ry++, "DEBUG: Starting to create Slavers card...", TUIRenderer.COLOR_RED);
                ry++;

                Slavers slaversCard = null;
                if (gameSnapshot.getSlaversCard() != null) {
                    AdventureCardData cardData = gameSnapshot.getSlaversCard();
                    buffer.writeString(rightCol, ry++, "DEBUG: Creating Slavers card with data...", TUIRenderer.COLOR_RED);
                    ry++;

                    buffer.writeString(rightCol, ry++, "DEBUG: cannonStrength = " + cardData.getCannonStrength(), TUIRenderer.COLOR_RED);
                    ry++;
                    buffer.writeString(rightCol, ry++, "DEBUG: lostCargo = " + cardData.getLostCargo(), TUIRenderer.COLOR_RED);
                    ry++;
                    buffer.writeString(rightCol, ry++, "DEBUG: lostDays = " + cardData.getLostDays(), TUIRenderer.COLOR_RED);
                    ry++;
                    buffer.writeString(rightCol, ry++, "DEBUG: id = " + cardData.getId(), TUIRenderer.COLOR_RED);
                    ry++;
                    buffer.writeString(rightCol, ry++, "DEBUG: level = " + cardData.getLevel(), TUIRenderer.COLOR_RED);
                    ry++;

                    slaversCard = new Slavers(
                            cardData.getLostCargo() != null ? cardData.getLostCargo().intValue() : 0,
                            cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                            cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                            cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                            cardData.getId(),
                            cardData.getLevel()
                    );
                    buffer.writeString(rightCol, ry++, "DEBUG: Slavers card created successfully!", TUIRenderer.COLOR_RED);
                    ry++;
                }

                // Create a temporary state object
                int currentPlayerIndex = 0; // Default
                if (gameSnapshot.getLastActionPlayer() != null) {
                    // Debug: show what lastActionPlayer contains
                    buffer.writeString(rightCol, ry++, "DEBUG: lastActionPlayer = " + gameSnapshot.getLastActionPlayer(), TUIRenderer.COLOR_RED);
                    ry++;

                    // Try to find the player index from the last action player in RANKING (not players list)
                    for (int i = 0; i < game.getRanking().size(); i++) {
                        String playerName = game.getRanking().get(i).getKey().getNickname();
                        buffer.writeString(rightCol, ry++, "DEBUG: Checking ranking " + i + " = " + playerName, TUIRenderer.COLOR_RED);
                        ry++;

                        if (playerName.equals(gameSnapshot.getLastActionPlayer())) {
                            currentPlayerIndex = i;
                            buffer.writeString(rightCol, ry++, "DEBUG: Found match in ranking! currentPlayerIndex = " + i, TUIRenderer.COLOR_RED);
                            ry++;
                            break;
                        }
                    }
                } else {
                    buffer.writeString(rightCol, ry++, "DEBUG: lastActionPlayer is NULL", TUIRenderer.COLOR_RED);
                    ry++;
                }

                buffer.writeString(rightCol, ry++, "DEBUG: Final currentPlayerIndex = " + currentPlayerIndex, TUIRenderer.COLOR_RED);
                ry++;

                buffer.writeString(rightCol, ry++, "DEBUG: About to create DeclareCannonPowerState...", TUIRenderer.COLOR_RED);
                ry++;
                buffer.writeString(rightCol, ry++, "DEBUG: slaversCard is " + (slaversCard != null ? "NOT NULL" : "NULL"), TUIRenderer.COLOR_RED);
                ry++;
                buffer.writeString(rightCol, ry++, "DEBUG: game is " + (game != null ? "NOT NULL" : "NULL"), TUIRenderer.COLOR_RED);
                ry++;

                org.example.States.Slavers.DeclareCannonPowerState tempState = new org.example.States.Slavers.DeclareCannonPowerState(game, slaversCard, currentPlayerIndex, slaversCard != null ? slaversCard.getCannonStrength() : 0);

                buffer.writeString(rightCol, ry++, "DEBUG: DeclareCannonPowerState created successfully!", TUIRenderer.COLOR_RED);
                ry++;

                // Display state information using the temporary state
                String statusMsg = getCannonPowerStatusMessage(tempState, player);
                if (!statusMsg.isEmpty()) {
                    buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                    ry++;
                }
                ry = renderCannonPowerDetails(buffer, rightCol, ry, maxY, tempState, player);

            } catch (Exception e) {
                buffer.writeString(rightCol, ry++, "DEBUG: Error creating temp state: " + e.getMessage(), TUIRenderer.COLOR_RED);
                ry++;
            }
        }
    }

    private String getCannonPowerStatusMessage(DeclareCannonPowerState cannonState, Player player) {
        Player currentPlayer = cannonState.getCurrentPlayerObject();
        // DEBUG: print nicknames and comparison
        if (currentPlayer != null) {
            System.out.println("DEBUG: currentPlayer nickname = '" + currentPlayer.getNickname() + "'");
            System.out.println("DEBUG: player nickname = '" + player.getNickname() + "'");
            System.out.println("DEBUG: equals? " + currentPlayer.getNickname().equals(player.getNickname()));
        }
        if (currentPlayer != null && currentPlayer.getNickname().equals(player.getNickname())) {
            double currentPower = cannonState.getCannonPower();
            int enemyPower = cannonState.getCannonPowerEnemy();
            return String.format("🎯 YOUR TURN: Select cannons and batteries! Current power: %.1f vs Enemy: %d",
                    currentPower, enemyPower);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to declare cannon power...";
        }
        return "⏳ Waiting for player to declare cannon power...";
    }

    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                         DeclareCannonPowerState cannonState, Player player) {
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

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSlaversCard();
        if (cardData != null && "Slavers".equals(cardData.getCardType())) {
            Slavers tempCard = new Slavers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo().intValue() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                    cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            SlaversTUIView cardView = new SlaversTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    public int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, DeclareCannonPowerState state){
        Slavers card = state.getCard();
        if(card != null){
            SlaversTUIView cardView = new SlaversTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            int linesRendered = 0;
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
                linesRendered++;
            }
            return linesRendered;
        }
        return 0;
    }

    public String renderAvailableCommands() {
        return """
                quit                            - Exit the game
                choose battery <row> <col>      - Select/deselect battery for cannon power
                declare cannon <row> <col>      - Select/deselect double cannon
                ready - Confirm cannon power and fight slavers
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SLAVERS CANNON POWER - Declare your strength! 🔫";
    }
}
