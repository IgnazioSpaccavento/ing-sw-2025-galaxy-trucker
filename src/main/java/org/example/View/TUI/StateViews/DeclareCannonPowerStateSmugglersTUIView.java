package org.example.View.TUI.StateViews;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.*;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardData.*;
import org.example.AdventureCard.*;
import org.example.States.Smugglers.*;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.awt.*;
import java.util.*;
import java.util.List;

public class DeclareCannonPowerStateSmugglersTUIView implements StateTUIView {
    private Game game;
    private org.example.Network.DTO.GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStateSmugglersTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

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
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        DeclareCannonPowerState declareState = null;
        if(game != null && game.getCurrState() instanceof org.example.States.Smugglers.DeclareCannonPowerState)
            declareState = (org.example.States.Smugglers.DeclareCannonPowerState) game.getCurrState();

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSmugglersCard() != null) {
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

        if (declareState != null){
            String status = getCannonPowerStatusMessage(declareState, player);
            if(!status.isEmpty()){
                buffer.writeString(rightCol, ry++, status, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderCannonPowerDetails(buffer, rightCol, ry, maxY, declareState, player);
        } else if (gameSnapshot != null) {
            // Try to create a temporary state object from snapshot
            try {
                buffer.writeString(rightCol, ry++, "DEBUG: Starting to create Smugglers card...", TUIRenderer.COLOR_RED);
                ry++;

                Smugglers smugglersCard = null;
                if (gameSnapshot.getSmugglersCard() != null) {
                    AdventureCardData cardData = gameSnapshot.getSmugglersCard();
                    buffer.writeString(rightCol, ry++, "DEBUG: Creating Smugglers card with data...", TUIRenderer.COLOR_RED);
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

                    smugglersCard = new Smugglers(
                            cardData.getLostCargo() != null ? cardData.getLostCargo().intValue() : 0,
                            cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                            new ArrayList<>(cardData.getCargo()),
                            cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                            cardData.getId(),
                            cardData.getLevel()
                    );
                    buffer.writeString(rightCol, ry++, "DEBUG: Smugglers card created successfully!", TUIRenderer.COLOR_RED);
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
                buffer.writeString(rightCol, ry++, "DEBUG: smugglersCard is " + (smugglersCard != null ? "NOT NULL" : "NULL"), TUIRenderer.COLOR_RED);
                ry++;
                buffer.writeString(rightCol, ry++, "DEBUG: game is " + (game != null ? "NOT NULL" : "NULL"), TUIRenderer.COLOR_RED);
                ry++;

                org.example.States.Smugglers.DeclareCannonPowerState tempState = new org.example.States.Smugglers.DeclareCannonPowerState(game, smugglersCard, currentPlayerIndex, smugglersCard != null ? smugglersCard.getCannonStrength() : 0);

                buffer.writeString(rightCol, ry++, "DEBUG: DeclareCannonPowerState created successfully!", TUIRenderer.COLOR_RED);
                ry++;

                // Display state information using the temporary state
                String status = getCannonPowerStatusMessage(tempState, player);
                if (!status.isEmpty()) {
                    buffer.writeString(rightCol, ry++, status, TUIRenderer.COLOR_BRIGHT_CYAN);
                    ry++;
                }
                ry = renderCannonPowerDetails(buffer, rightCol, ry, maxY, tempState, player);

            } catch (Exception e) {
                buffer.writeString(rightCol, ry++, "DEBUG: Error creating temp state: " + e.getMessage(), TUIRenderer.COLOR_RED);
                ry++;
            }
        }
    }

    // Metodo helper per ottenere una singola riga di status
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
            return String.format("🎯 YOUR TURN: Select cannons and batteries! Current power: %.1f", currentPower);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to declare cannon power...";
        }
        return "⏳ Waiting for player to declare cannon power...";
    }

    private int renderCannonPowerDetails(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DeclareCannonPowerState cannonState, Player player) {
        buffer.writeString(startX, currentY++, "🔫 Cannon Power Configuration:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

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

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSmugglersCard();
        if (cardData != null && "Smugglers".equals(cardData.getCardType())) {
            Smugglers tempCard = new Smugglers(
                    cardData.getLostCargo() != null ? cardData.getLostCargo().intValue() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                    new ArrayList<>(cardData.getCargo()),
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            SmugglersTUIView cardView = new SmugglersTUIView();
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

    public String renderAvailableCommands() {
        return  """
                quit                            - Exit the game
                choose battery <row> <col>      - Select/deselect battery for cannon power
                declare cannon <row> <col>      - Select/deselect double cannon
                ready - Confirm cannon power and fight slavers
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 SMUGGLERS CANNON POWER - Declare your strength! 🔫";
    }
}
