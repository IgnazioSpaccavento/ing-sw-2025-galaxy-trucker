package org.example.View.TUI.StateViews;

import org.example.AdventureCard.*;
import org.example.AdventureCard.ExternalAttack.*;
import org.example.Components.Component;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.*;
import org.example.Player;
import org.example.States.Pirates.SmallCannonFireState;
import org.example.View.TUI.AdventureCardViews.PiratesTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.CircularGameBoardTUIView;

import java.awt.*;
import java.util.*;
import java.util.List;

public class SmallCannonFireStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private Pirates card;

    public SmallCannonFireStateTUIView(Game game) {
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

        // right column
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getPiratesCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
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

        ry = renderCannonFireInfo(buffer, rightCol, ry++, player);
        buffer.writeString(rightCol-5, ry++, getStatusMessage(player), TUIRenderer.COLOR_BRIGHT_GREEN);
        ry++;

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String getStatusMessage(Player player) {
        if (gameSnapshot.getChooseShipPart()) {
            return "🔧 Choose which ship part to keep after component destruction!";
        }

        String currentPlayer = gameSnapshot.getCurrentPlayer().getNickname();
        String terminalPlayer = player.getNickname();
        if (currentPlayer != null && currentPlayer.equals(terminalPlayer))
            return "🎯 Your turn! Defend against cannon fire or accept the hit!";
        else return "⏳ Waiting for " + currentPlayer + " to handle cannon fire...";
    }

    private int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getPiratesCard();
        if (cardData != null && "Pirates".equals(cardData.getCardType())) {
            Pirates tempCard = new Pirates(
                    cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                    cardData.getCredit() != null ? cardData.getCredit() : 0,
                    new ArrayList<>(),
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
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

    private int renderCannonFireInfo(TUIScreenBuffer buffer, int startX, int currentY, Player player) {
        int direction = gameSnapshot.getCurrentCannonFireDirection();
        String dir;
        switch (direction){
            case 0 -> dir = "↓";
            case 1 -> dir = "←";
            case 2 -> dir = "→";
            case 3 -> dir = "↑";
            default -> dir = "ERROR";
        }
        buffer.writeString(startX + 2, currentY++, "⚠️ Attack Direction:️" + dir, TUIRenderer.COLOR_RED);

        int diceValue = gameSnapshot.getDices();
        boolean needsDice = gameSnapshot.getNeedsDiceThrow();
        if (needsDice) {
            buffer.writeString(startX + 2, currentY++, "🎲 Throw dices!", TUIRenderer.COLOR_WHITE);
        } else {
            buffer.writeString(startX + 2, currentY++, "🎲 Dices result: " + gameSnapshot.getDices(), TUIRenderer.COLOR_WHITE);
        }
        currentY++;

        String terminalPlayer = player.getNickname();
        String currentPlayer = gameSnapshot.getCurrentPlayer().getNickname();
        if (currentPlayer.equals(terminalPlayer) && diceValue > 0) {
            buffer.writeString(startX + 2, currentY++, "🛡️ Defense Options:", TUIRenderer.COLOR_BRIGHT_CYAN);
            List<MutablePair<Component, Point>> shields = player.getShip().getComponentType(Shield.class);
            if (!shields.isEmpty()) {
                for(int i = 0; i < shields.size(); i++){
                    Shield currShield = (Shield) shields.get(i).getKey();
                    Point coord = shields.get(i).getValue();
                    if(currShield.getDir1() == direction || currShield.getDir2() == direction)
                        buffer.writeString(startX + 4, currentY++, String.format("%d. Shield in: (%d, %d)", i, coord.x, coord.y), TUIRenderer.COLOR_GREEN);
                }

                List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
                int availableBatteries = 0;
                for (MutablePair<Component, Point> battery : batteries) {
                    BatteryComponent bat = (BatteryComponent) battery.getKey();
                    if (bat.getAvailability() > 0) {
                        availableBatteries++;
                    }
                }
                buffer.writeString(startX + 4, currentY++, "🔋 Available batteries: " + availableBatteries, TUIRenderer.COLOR_WHITE);
            } else {
                buffer.writeString(startX + 4, currentY++, "❌ No shield available", TUIRenderer.COLOR_RED);
                buffer.writeString(startX + 4, currentY++, "You must accept the hit", TUIRenderer.COLOR_YELLOW);
            }
            currentY++;
        }

        if (gameSnapshot.getChooseShipPart() && currentPlayer.equals(terminalPlayer)) {
            buffer.writeString(startX + 2, currentY++, "🔧 Component Destroyed! Choose ship part:", TUIRenderer.COLOR_BRIGHT_RED);
            List<List<Point>> shipParts = gameSnapshot.getShipParts();
            if (shipParts != null && !shipParts.isEmpty()) {
                for (int i = 0; i < shipParts.size(); i++) {
                    List<Point> part = shipParts.get(i);
                    String partInfo = String.format("  %d. Part with %d components", i, part.size());
                    buffer.writeString(startX + 4, currentY++, partInfo, TUIRenderer.COLOR_WHITE);

                    StringBuilder positions = new StringBuilder("     Positions: ");
                    for (int j = 0; j < Math.min(part.size(), 3); j++) {
                        Point pos = part.get(j);
                        positions.append("(").append(pos.x).append(",").append(pos.y).append(")");
                        if (j < Math.min(part.size(), 3) - 1) positions.append(", ");
                    }
                    if (part.size() > 3) {
                        positions.append("...");
                    }
                    buffer.writeString(startX + 4, currentY++, positions.toString(), TUIRenderer.COLOR_BRIGHT_CYAN);
                }
            }
            currentY++;
        }

        return currentY + 1;
    }

    @Override
    public String renderAvailableCommands() {
        return """
                throw dices                 - Roll dice for cannon attack
                activate <row> <col>        - Use shield (if available)
                choose ship part <index>    - Choose ship part to keep
                pass                        - Skip
                quit                        - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "💥 SMALL CANNON FIRE 💥";
    }
}
