package org.example.View.TUI.StateViews;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.MeteorSwarm.DefendSmallMeteor;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.MeteorSwarmTUIView;
import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;

import java.awt.Point;
import java.util.List;
import java.util.Deque;
import java.util.LinkedList;

public class DefendSmallMeteorTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DefendSmallMeteorTUIView(Game game) {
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

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        // Card:
        DefendSmallMeteor meteorState = null;
        if(game != null && game.getCurrState() instanceof DefendSmallMeteor)
            meteorState = (DefendSmallMeteor) game.getCurrState();

        if (gameSnapshot != null && gameSnapshot.getMeteorSwarmCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 10;
        }
        else if (meteorState != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, meteorState);
            ry += 10;
        }

        buffer.writeString(rightCol, ry++, "\uD83D\uDCA1 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        if (meteorState != null) {
            String statusMsg = getMeteorDefenseStatusMessage(meteorState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderMeteorDefenseInfo(buffer, rightCol, ry, maxY, meteorState, player);
        }
    }


    private String getMeteorDefenseStatusMessage(DefendSmallMeteor meteorState, Player player) {
        try {
            int playerIndex = game.getPlayerIndex(player);

            if (meteorState.isChooseShipPart()) {
                return "🚨 CHOOSE SHIP PART: Select which part of your ship to lose!";
            }

            if (meteorState.getReady().get(playerIndex) == 1) {
                return "✅ You are ready - waiting for other players...";
            }

            if (playerIndex < meteorState.getDefended().size()) {
                int defenseStatus = meteorState.getDefended().get(playerIndex);
                switch (defenseStatus) {
                    case 0:
                        return "💥 METEOR HIT: Your ship was damaged!";
                    case 1:
                        return "🛡️ AUTOMATICALLY DEFENDED: Your ship surface protected you!";
                    case 2:
                        return "⚡ YOUR TURN: Use a shield to defend or take damage!";
                    default:
                        return "🌌 Preparing meteor defense...";
                }
            }

            return "🌌 Preparing meteor defense...";
        } catch (Exception e) {
            return "⚠️ Meteor incoming - prepare your defenses!";
        }
    }

    private int renderMeteorDefenseInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, DefendSmallMeteor meteorState, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX, currentY++, "☄️ Meteor Defense System:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sul meteorite
        buffer.writeString(startX + 2, currentY++, "🎯 Meteor Information:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, String.format("Direction: %s", getDirectionName(meteorState.getDirection())), TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, String.format("Impact Position: %d", meteorState.getDiceResult()), TUIRenderer.COLOR_WHITE);
        currentY++;

        // Stato di difesa del giocatore
        int playerIndex = game.getPlayerIndex(player);

        if (playerIndex < meteorState.getDefended().size()) {
            int defenseStatus = meteorState.getDefended().get(playerIndex);
            renderPlayerDefenseStatus(buffer, startX, currentY, defenseStatus, player);
            currentY += 6;
        }

        // Controlli di difesa disponibili
        if (playerIndex < meteorState.getDefended().size() && meteorState.getDefended().get(playerIndex) == 2) {
            currentY = renderDefenseOptions(buffer, startX, currentY, maxY, player, meteorState.getDirection());
        }

        // Mostra scelte parti della nave se necessario
        if (meteorState.isChooseShipPart() && meteorState.getShipPart() != null) {
            currentY = renderShipPartChoices(buffer, startX, currentY, maxY, meteorState.getShipPart());
        }

        return currentY + 1;
    }

    private void renderPlayerDefenseStatus(TUIScreenBuffer buffer, int startX, int currentY, int defenseStatus, Player player) {
        buffer.writeString(startX + 2, currentY++, "🛡️ Your Defense Status:", TUIRenderer.COLOR_CYAN);

        switch (defenseStatus) {
            case 0:
                buffer.writeString(startX + 4, currentY++, "💥 DAMAGED: Meteor hit your ship!", TUIRenderer.COLOR_BRIGHT_RED);
                buffer.writeString(startX + 4, currentY++, "• No smooth connections found", TUIRenderer.COLOR_WHITE);
                buffer.writeString(startX + 4, currentY++, "• No shields or batteries available", TUIRenderer.COLOR_WHITE);
                break;
            case 1:
                buffer.writeString(startX + 4, currentY++, "✅ DEFENDED: Smooth surface deflected meteor!", TUIRenderer.COLOR_BRIGHT_GREEN);
                buffer.writeString(startX + 4, currentY++, "• Your ship's surface connections saved you", TUIRenderer.COLOR_WHITE);
                break;
            case 2:
                buffer.writeString(startX + 4, currentY++, "⚡ ACTION REQUIRED: Use shield or take damage!", TUIRenderer.COLOR_BRIGHT_YELLOW);
                buffer.writeString(startX + 4, currentY++, "• You can activate a shield with a battery", TUIRenderer.COLOR_WHITE);
                buffer.writeString(startX + 4, currentY++, "• Or choose to take the damage (pass)", TUIRenderer.COLOR_WHITE);
                break;
            default:
                buffer.writeString(startX + 4, currentY++, "🌌 Analyzing meteor trajectory...", TUIRenderer.COLOR_WHITE);
                break;
        }
    }

    private int renderDefenseOptions(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player, Direction direction) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX + 2, currentY++, "⚔️ Defense Options:", TUIRenderer.COLOR_YELLOW);
        currentY++;

        // Mostra scudi disponibili
        List<MutablePair<Component, Point>> shields = player.getShip().getComponentType(Shield.class);
        if (!shields.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "🛡️ Available Shields:", TUIRenderer.COLOR_CYAN);
            for (int i = 0; i < shields.size() && currentY < maxY; i++) {
                Shield shield = (Shield) shields.get(i).getKey();
                Point pos = shields.get(i).getValue();

                boolean canDefend = (shield.getDir1() == direction.getDirection() ||
                        shield.getDir2() == direction.getDirection());

                String shieldInfo = String.format("  Shield at (%d,%d) - Directions: %d,%d",
                        pos.x, pos.y, shield.getDir1(), shield.getDir2());

                String color = canDefend ? TUIRenderer.COLOR_GREEN : TUIRenderer.COLOR_BRIGHT_BLACK;
                buffer.writeString(startX + 6, currentY++, shieldInfo, color);

                if (canDefend) {
                    buffer.writeString(startX + 8, currentY++, "→ Can defend against this meteor!", TUIRenderer.COLOR_BRIGHT_GREEN);
                }
            }
        } else {
            buffer.writeString(startX + 4, currentY++, "❌ No shields available", TUIRenderer.COLOR_RED);
        }

        currentY++;

        // Mostra batterie disponibili
        List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
        int availableBatteries = 0;
        for (MutablePair<Component, Point> batteryPair : batteries) {
            BatteryComponent battery = (BatteryComponent) batteryPair.getKey();
            if (battery.getAvailability() > 0) {
                availableBatteries++;
            }
        }

        buffer.writeString(startX + 4, currentY++, String.format("🔋 Available Batteries: %d", availableBatteries),
                availableBatteries > 0 ? TUIRenderer.COLOR_GREEN : TUIRenderer.COLOR_RED);

        return currentY;
    }

    private int renderShipPartChoices(TUIScreenBuffer buffer, int startX, int currentY, int maxY, List<List<Point>> shipParts) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX + 2, currentY++, "🚨 Choose Ship Part to Lose:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        for (int i = 0; i < shipParts.size() && currentY < maxY; i++) {
            List<Point> part = shipParts.get(i);
            String partInfo = String.format("  %d. Part with %d components", i, part.size());
            buffer.writeString(startX + 4, currentY++, partInfo, TUIRenderer.COLOR_YELLOW);

            // Mostra le prime coordinate della parte
            if (!part.isEmpty() && currentY < maxY) {
                String coords = "     Coordinates: ";
                for (int j = 0; j < Math.min(3, part.size()); j++) {
                    Point p = part.get(j);
                    coords += String.format("(%d,%d)", p.x, p.y);
                    if (j < Math.min(2, part.size() - 1)) coords += ", ";
                }
                if (part.size() > 3) coords += "...";
                buffer.writeString(startX + 4, currentY++, coords, TUIRenderer.COLOR_WHITE);
            }
        }

        if (currentY < maxY) {
            buffer.writeString(startX + 4, currentY++, "Use: choose part ship <index>", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        return currentY;
    }

    private String getDirectionName(Direction direction) {
        if (direction == null) return "Unknown";
        switch (direction.getDirection()) {
            case 0: return "North (Top)";
            case 1: return "East (Right)";
            case 2: return "South (Bottom)";
            case 3: return "West (Left)";
            default: return "Unknown (" + direction.getDirection() + ")";
        }
    }

    public void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getMeteorSwarmCard();
        if (cardData != null && "MeteorSwarm".equals(cardData.getCardType())) {
            Deque<org.example.AdventureCard.ExternalAttack.Meteor> meteors = new LinkedList<>();
            MeteorSwarm tempCard = new MeteorSwarm(meteors, cardData.getId(), cardData.getLevel());
            MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }
    }

    public void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, DefendSmallMeteor state) {
        MeteorSwarm card = state.getCard();
        if(card != null){
            MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "☄️ Meteor Swarm Card", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
    }

    public String renderAvailableCommands() {
        return """
                choose part ship <index>    - Choose which ship part to lose
                activate <row> <col>        - Activate shield with battery at position
                pass                        - Take meteor damage (don't use shield)
                ready                       - Confirm your choice
                quit                        - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "☄️ DEFEND SMALL METEOR - Protect your ship! ☄️";
    }
}
