package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Pirates.DeclareCannonPowerState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;

public class DeclareCannonPowerStatePiratesTUIView implements StateTUIView {
    private final Game game;
    private GameStateSnapshot gameSnapshot;

    public DeclareCannonPowerStatePiratesTUIView(Game game) {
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

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }

        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        Double currentCannonPower = gameSnapshot != null ? gameSnapshot.getCannonPower() : null;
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
        if (currentPlayerNick != null) {
            buffer.writeString(rightCol, ry++, "🎯 " + currentPlayerNick + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
            ry++;
        }
        if (currentCannonPower != null) {
            buffer.writeString(rightCol, ry++, String.format("🎯 CURRENT CANNON POWER: %.1f", currentCannonPower), TUIRenderer.COLOR_BRIGHT_CYAN);
            ry++;
        }
        // Mostra dettagli SOLO se è il tuo turno
        if (gameSnapshot != null && myIndex == gameSnapshot.getCurrentPlayerIndex()) {
            // Visualizza cannoni disponibili
            List<MutablePair<Component, Point>> cannons = player.getShip().getComponentType(DoubleCannon.class);
            if (!cannons.isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, "Available Double Cannons:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < cannons.size() && ry < maxY; i++) {
                    DoubleCannon cannon = (DoubleCannon) cannons.get(i).getKey();
                    Point pos = cannons.get(i).getValue();
                    String cannonInfo = String.format("  %d. Cannon at (%d,%d) - Power: %s",
                            i, pos.x, pos.y, cannon.getFront() == org.example.EnumerationType.ConnectionType.FUNCTION ? "2" : "1");
                    buffer.writeString(rightCol + 4, ry++, cannonInfo, TUIRenderer.COLOR_WHITE);
                }
            } else {
                buffer.writeString(rightCol + 2, ry++, "No double cannons available", TUIRenderer.COLOR_RED);
            }
            ry++;
            // Visualizza batterie disponibili
            List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
            if (!batteries.isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, "Available Batteries:", TUIRenderer.COLOR_CYAN);
                for (int i = 0; i < batteries.size() && ry < maxY; i++) {
                    BatteryComponent battery = (BatteryComponent) batteries.get(i).getKey();
                    Point pos = batteries.get(i).getValue();
                    String batteryInfo = String.format("  %d. Battery at (%d,%d) - Available: %d",
                            i, pos.x, pos.y, battery.getAvailability());
                    buffer.writeString(rightCol + 4, ry++, batteryInfo, TUIRenderer.COLOR_WHITE);
                }
            } else {
                buffer.writeString(rightCol + 2, ry++, "No batteries available", TUIRenderer.COLOR_RED);
            }
            ry++;
            // Potenza attuale e stato scontro
            double enemyPower = gameSnapshot != null && gameSnapshot.getPiratesCard() != null && gameSnapshot.getPiratesCard().getCannonStrength() != null ? gameSnapshot.getPiratesCard().getCannonStrength() : 0;
            buffer.writeString(rightCol + 2, ry++, String.format("Current Cannon Power: %.1f", currentCannonPower != null ? currentCannonPower : 0), TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(rightCol + 2, ry++, String.format("Enemy Cannon Power: %d", enemyPower), TUIRenderer.COLOR_BRIGHT_RED);
            double singleCannonPower = player.getShip().getSingleCannonStrength();
            if (singleCannonPower > 0) {
                buffer.writeString(rightCol + 2, ry++, String.format("Single Cannons Power: %.0f", singleCannonPower), TUIRenderer.COLOR_GREEN);
            }
            int purpleAlien = player.getShip().getPurpleAlien();
            if (purpleAlien > 0 && (currentCannonPower != null && currentCannonPower > 0)) {
                buffer.writeString(rightCol + 2, ry++, String.format("Purple Alien Bonus: +%d", purpleAlien), TUIRenderer.COLOR_PURPLE);
            }
            // Stato scontro (vincendo/pareggiando/perdendo)
            if (currentCannonPower != null) {
                if (currentCannonPower > enemyPower) {
                    buffer.writeString(rightCol + 2, ry++, "You are WINNING this battle!", TUIRenderer.COLOR_BRIGHT_GREEN);
                } else if (currentCannonPower < enemyPower) {
                    buffer.writeString(rightCol + 2, ry++, "You are LOSING this battle!", TUIRenderer.COLOR_BRIGHT_RED);
                } else {
                    buffer.writeString(rightCol + 2, ry++, "You are TIED with the enemy!", TUIRenderer.COLOR_BRIGHT_YELLOW);
                }
            }
        }
        // Mostra la lista dei giocatori sconfitti
        if (gameSnapshot != null && gameSnapshot.getDefeatedPlayers() != null && !gameSnapshot.getDefeatedPlayers().isEmpty()) {
            buffer.writeString(rightCol, ry++, "💀 Defeated Players:", TUIRenderer.COLOR_BRIGHT_RED);
            for (String defeated : gameSnapshot.getDefeatedPlayers()) {
                buffer.writeString(rightCol + 2, ry++, defeated, TUIRenderer.COLOR_RED);
            }
            ry++;
        }
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPiratesCard();
        if (cardData != null && "Pirates".equals(cardData.getCardType())) {
            Pirates tempCard = new Pirates(
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength().intValue() : 0,
                    cardData.getCredit() != null ? cardData.getCredit().intValue() : 0,
                    new ArrayList<>(),
                    cardData.getLostDays() != null ? cardData.getLostDays().intValue() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            PiratesTUIView cardView = new PiratesTUIView();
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

    @Override
    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose battery <battery_index> - Select/deselect battery
                declare double cannon <cannon_index> - Select/deselect cannon
                ready - Confirm cannon power declaration
                """;
    }

    @Override
    public String getStateTitle() {
        return "🔫 PIRATES CANNON POWER - Declare your strength! 🔫";
    }
}
