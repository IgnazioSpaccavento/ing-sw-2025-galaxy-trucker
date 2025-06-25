package org.example.View.TUI.StateViews;

import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.MeteorSwarmTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.awt.Point;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

public class DefendSmallMeteorTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private MeteorSwarm card;
    private Direction direction;
    private int diceResult;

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

        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot != null && gameSnapshot.getMeteorSwarmCard() != null) {
            this.card = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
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

        if (gameSnapshot != null) {
            ry = renderMeteorDefenseStatus(buffer, rightCol, ry, maxY, player);
            ry = renderMeteorImpactInfo(buffer, rightCol, ry, maxY);
            ry = renderDefenseOptionsInfo(buffer, rightCol, ry, maxY, player);
            ry = renderReadyPlayersInfo(buffer, rightCol, ry, maxY);
            ry = renderRecentActions(buffer, rightCol, ry, maxY);
        }
    }

    private MeteorSwarm renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getMeteorSwarmCard();
        MeteorSwarm tempCard = null;

        if (cardData != null && "MeteorSwarm".equals(cardData.getCardType())) {
            Deque<org.example.AdventureCard.ExternalAttack.Meteor> meteors = new LinkedList<>();
            tempCard = new MeteorSwarm(meteors, cardData.getId(), cardData.getLevel());

            MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }

        return tempCard;
    }

    private int renderMeteorDefenseStatus(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX, currentY++, "☄️ METEOR DEFENSE STATUS ☄️", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        String statusMessage = getMeteorStatusFromSnapshot(player);
        String statusColor = getStatusColor(statusMessage);

        buffer.writeString(startX, currentY++, statusMessage, statusColor);
        currentY++;

        boolean chooseShipPart = gameSnapshot.getChooseShipPart();
        if (chooseShipPart) {
            buffer.writeString(startX, currentY++, "🚨 ACTION NEEDED: Choose ship part to lose!", TUIRenderer.COLOR_BRIGHT_RED);
            buffer.writeString(startX + 2, currentY++, "Use 'choose part ship <index>' command", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        return currentY + 1;
    }

    private int renderMeteorImpactInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX, currentY++, "🎯 Meteor Impact Analysis:", TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;

        int diceValue = gameSnapshot.getDices();
        if (diceValue > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Impact Position: %d", diceValue), TUIRenderer.COLOR_WHITE);
        }

        String weakPlayer = gameSnapshot.getWeakPlayer();
        if (weakPlayer != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Target Player: %s", weakPlayer), TUIRenderer.COLOR_YELLOW);
        }

        boolean canUseShield = gameSnapshot.getCanUseShield();
        if (canUseShield) {
            buffer.writeString(startX + 2, currentY++, "🛡️ Shield Defense Available", TUIRenderer.COLOR_GREEN);
        } else {
            buffer.writeString(startX + 2, currentY++, "❌ No Shield Defense Available", TUIRenderer.COLOR_RED);
        }

        return currentY + 1;
    }

    private int renderDefenseOptionsInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 10) return currentY;

        boolean isPlayerTurn = gameSnapshot.getIsPlayerTurn();
        boolean canUseShield = gameSnapshot.getCanUseShield();

        if (isPlayerTurn && canUseShield) {
            buffer.writeString(startX, currentY++, "⚔️ Your Defense Options:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            currentY++;

            List<MutablePair<Component, Point>> shields = player.getShip().getComponentType(Shield.class);
            if (!shields.isEmpty()) {
                buffer.writeString(startX + 2, currentY++, "🛡️ Available Shields:", TUIRenderer.COLOR_CYAN);
                for (MutablePair<Component, Point> shieldPair : shields) {
                    Shield shield = (Shield) shieldPair.getKey();
                    Point pos = shieldPair.getValue();
                    String shieldInfo = String.format("• Shield at (%d,%d) - Directions: %d,%d",
                            pos.x, pos.y, shield.getDir1(), shield.getDir2());
                    buffer.writeString(startX + 4, currentY++, shieldInfo, TUIRenderer.COLOR_WHITE);
                }
            } else {
                buffer.writeString(startX + 2, currentY++, "❌ No shields available", TUIRenderer.COLOR_RED);
            }

            currentY++;

            List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
            int availableBatteries = 0;
            for (MutablePair<Component, Point> batteryPair : batteries) {
                BatteryComponent battery = (BatteryComponent) batteryPair.getKey();
                if (battery.getAvailability() > 0) {
                    availableBatteries++;
                }
            }

            buffer.writeString(startX + 2, currentY++, String.format("🔋 Available Batteries: %d", availableBatteries),
                    availableBatteries > 0 ? TUIRenderer.COLOR_GREEN : TUIRenderer.COLOR_RED);

            if (availableBatteries > 0) {
                buffer.writeString(startX + 4, currentY++, "Use 'activate <row> <col>' to use shield", TUIRenderer.COLOR_BRIGHT_CYAN);
            }
            buffer.writeString(startX + 4, currentY++, "Use 'pass' to take damage instead", TUIRenderer.COLOR_BRIGHT_CYAN);
        } else if (isPlayerTurn) {
            buffer.writeString(startX, currentY++, "⏰ YOUR TURN:", TUIRenderer.COLOR_BRIGHT_YELLOW);
            buffer.writeString(startX + 2, currentY++, "Use 'ready' when you're prepared to continue", TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        List<List<Point>> shipParts = gameSnapshot.getShipParts();
        if (shipParts != null && !shipParts.isEmpty()) {
            currentY = renderShipPartChoices(buffer, startX, currentY, maxY, shipParts);
        }

        return currentY + 1;
    }

    private int renderShipPartChoices(TUIScreenBuffer buffer, int startX, int currentY, int maxY, List<List<Point>> shipParts) {
        if (currentY >= maxY - 5) return currentY;

        buffer.writeString(startX, currentY++, "🚨 Ship Parts to Choose From:", TUIRenderer.COLOR_BRIGHT_RED);
        currentY++;

        for (int i = 0; i < shipParts.size() && currentY < maxY; i++) {
            List<Point> part = shipParts.get(i);
            String partInfo = String.format("  %d. Part with %d components", i, part.size());
            buffer.writeString(startX + 2, currentY++, partInfo, TUIRenderer.COLOR_YELLOW);

            if (!part.isEmpty() && currentY < maxY) {
                String coords = "     Coordinates: ";
                for (int j = 0; j < Math.min(3, part.size()); j++) {
                    Point p = part.get(j);
                    coords += String.format("(%d,%d)", p.x, p.y);
                    if (j < Math.min(2, part.size() - 1)) coords += ", ";
                }
                if (part.size() > 3) coords += "...";
                buffer.writeString(startX + 2, currentY++, coords, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY;
    }

    private int renderReadyPlayersInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 6) return currentY;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        int totalPlayers = gameSnapshot.getRanking() != null ? gameSnapshot.getRanking().size() : 0;

        buffer.writeString(startX, currentY++, "👥 Defense Status:", TUIRenderer.COLOR_BRIGHT_CYAN);

        if (readyPlayers != null && totalPlayers > 0) {
            buffer.writeString(startX + 2, currentY++, String.format("Ready: %d/%d players", readyPlayers.size(), totalPlayers), TUIRenderer.COLOR_WHITE);

            if (readyPlayers.size() == totalPlayers) {
                buffer.writeString(startX + 2, currentY++, "✅ All players defended - resolving meteor impact", TUIRenderer.COLOR_BRIGHT_GREEN);
            } else {
                buffer.writeString(startX + 2, currentY++, "⏳ Waiting for defense actions:", TUIRenderer.COLOR_CYAN);
                if (gameSnapshot.getRanking() != null) {
                    for (int i = 0; i < gameSnapshot.getRanking().size(); i++) {
                        String playerName = gameSnapshot.getRanking().get(i).getKey().getNickname();
                        if (!readyPlayers.contains(playerName)) {
                            buffer.writeString(startX + 4, currentY++, String.format("• %s", playerName), TUIRenderer.COLOR_YELLOW);
                        }
                    }
                }
            }
        }

        return currentY + 1;
    }

    private int renderRecentActions(TUIScreenBuffer buffer, int startX, int currentY, int maxY) {
        if (currentY >= maxY - 4) return currentY;

        String lastAction = gameSnapshot.getLastAction();
        String lastActionPlayer = gameSnapshot.getLastActionPlayer();

        if (lastAction != null && lastActionPlayer != null) {
            buffer.writeString(startX, currentY++, "📝 Recent Action:", TUIRenderer.COLOR_BRIGHT_CYAN);
            String actionText = "";
            switch (lastAction) {
                case "activateShield":
                    actionText = String.format("%s activated shield defense", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "takeMeteorDamage":
                    actionText = String.format("%s chose to take meteor damage", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_RED);
                    break;
                case "chooseShipPart":
                    actionText = String.format("%s chose which ship part to sacrifice", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_YELLOW);
                    break;
                case "readyDefense":
                    actionText = String.format("%s is ready to face meteor impact", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    private String getMeteorStatusFromSnapshot(Player player) {
        String weakPlayer = gameSnapshot.getWeakPlayer();
        boolean isPlayerTurn = gameSnapshot.getIsPlayerTurn();
        boolean chooseShipPart = gameSnapshot.getChooseShipPart();
        boolean needsDiceThrow = gameSnapshot.getNeedsDiceThrow();

        if (chooseShipPart) {
            return "🚨 CRITICAL: Choose which part of your ship to sacrifice!";
        }

        if (needsDiceThrow) {
            return "🎲 Rolling dice to determine meteor impact...";
        }

        if (weakPlayer != null && weakPlayer.equals(player.getNickname())) {
            if (isPlayerTurn) {
                return "⚡ YOUR TURN: Defend against the meteor or take damage!";
            } else {
                return "🎯 TARGETED: You are the meteor's primary target!";
            }
        }

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        if (readyPlayers != null && readyPlayers.contains(player.getNickname())) {
            return "✅ You are ready - waiting for other players to defend";
        }

        return "🌌 Preparing meteor defense systems...";
    }

    private String getStatusColor(String status) {
        if (status.contains("CRITICAL") || status.contains("TARGETED")) return TUIRenderer.COLOR_BRIGHT_RED;
        if (status.contains("YOUR TURN")) return TUIRenderer.COLOR_BRIGHT_YELLOW;
        if (status.contains("ready")) return TUIRenderer.COLOR_BRIGHT_GREEN;
        if (status.contains("Rolling dice")) return TUIRenderer.COLOR_CYAN;
        return TUIRenderer.COLOR_WHITE;
    }

    public String renderAvailableCommands() {
        return """
                choose part ship <index>    - Choose which ship part to lose
                activate <row> <col>        - Activate shield at position
                pass                        - Take meteor damage instead of defending
                ready                       - Confirm you're ready to continue
                quit                        - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "☄️ DEFEND SMALL METEOR - Incoming impact! ☄️";
    }
}