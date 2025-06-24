package org.example.View.TUI.StateViews;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.MeteorSwarm.DefendBigMeteor;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;
import org.example.View.TUI.AdventureCardViews.MeteorSwarmTUIView;
import org.example.AdventureCard.MeteorSwarm;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.EnumerationType.Direction;
import org.example.EnumerationType.Dimension;

public class DefendBigMeteorTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DefendBigMeteorTUIView(Game game) {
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
        int cardLinesCount = 0;

        DefendBigMeteor meteorState = null;
        if (game != null && game.getCurrState() instanceof DefendBigMeteor)
            meteorState = (DefendBigMeteor) game.getCurrState();

        // Card
        if (gameSnapshot != null && gameSnapshot.getMeteorSwarmCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        } else if (meteorState != null && meteorState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, meteorState);
            ry += 12;
        }
        if (meteorState != null) {
            ry = renderMeteorDefenseInfo(buffer, rightCol, ry, maxY, meteorState, player);
        }

        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // State information
        buffer.writeString(rightCol, ry++, "☄️ Big Meteor Defense", TUIRenderer.COLOR_BRIGHT_YELLOW);
        ry++;
        buffer.writeString(rightCol, ry++, "Defend against big meteor!", TUIRenderer.COLOR_BRIGHT_RED);
        ry++;

        if (meteorState != null) {
            String statusMsg = getStatusMessage(meteorState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(leftCol, y++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                y++;
            }
        }
    }

    private String getStatusMessage(DefendBigMeteor meteorState, Player player) {
        if (meteorState.isChooseShipPart() && meteorState.isPlayerReady(player)) {
            return "🔧 Choose which ship part to keep after meteor impact!";
        }

        int defenseStatus = meteorState.getPlayerDefenseStatus(player);
        switch (defenseStatus) {
            case 0:
                return "💥 No defense available - meteor will hit!";
            case 1:
                if (meteorState.isPlayerReady(player)) {
                    return "✅ Defended with single cannon - waiting for other players";
                } else {
                    return "🔋 Battery used for defense - waiting to confirm";
                }
            case 2:
                return "🎯 Double cannon available - choose to use battery or not";
            default:
                return "☄️ Big meteor incoming from " + meteorState.getDirection() + "!";
        }
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getMeteorSwarmCard();
        if (cardData != null && "MeteorSwarm".equals(cardData.getCardType())) {
            Deque<Meteor> meteors = new LinkedList<>();
            if (cardData.getCardSpecificData() != null && cardData.getCardSpecificData().get("meteors") instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> meteorList = (List<Map<String, Object>>) cardData.getCardSpecificData().get("meteors");
                for (Map<String, Object> meteorMap : meteorList) {
                    try {
                        Dimension dim = Dimension.valueOf((String) meteorMap.get("dimension"));
                        Direction dir = Direction.valueOf((String) meteorMap.get("direction"));
                        meteors.add(new Meteor(dir, dim));
                    } catch (Exception ignored) {}
                }
            }
            MeteorSwarm tempCard = new MeteorSwarm(meteors, cardData.getId(), cardData.getLevel());
            MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < Math.min(cardLines.length, 10) && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, DefendBigMeteor state) {
        MeteorSwarm card = state.getCard();
        if (card != null) {
            MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < Math.min(cardLines.length, 10) && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
    }

    private int renderMeteorDefenseInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                        DefendBigMeteor state, Player player) {
        if (currentY >= maxY - 20) return currentY;

        buffer.writeString(startX, currentY++, "☄️ Big Meteor Defense:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Meteor infos:
        buffer.writeString(startX + 2, currentY++, "Direction: " + state.getDirection(), TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 2, currentY++, "Impact Position: " + state.getDiceResultValue(), TUIRenderer.COLOR_BRIGHT_RED);
        buffer.writeString(startX + 2, currentY++, "Variable Position: " + state.getVariable(), TUIRenderer.COLOR_YELLOW);
        currentY++;

        // Status di difesa del giocatore
        int defenseStatus = state.getPlayerDefenseStatus(player);
        String defenseText = getDefenseStatusText(defenseStatus);
        String defenseColor = getDefenseStatusColor(defenseStatus);
        buffer.writeString(startX + 2, currentY++, "Your Defense Status: " + defenseText, defenseColor);
        currentY++;

        if (defenseStatus == 2 && !state.isPlayerReady(player)) {
            // Mostra opzioni di difesa per cannoni doppi
            buffer.writeString(startX + 2, currentY++, "🎯 Double Cannon Defense Options:", TUIRenderer.COLOR_BRIGHT_BLUE);

            List<MutablePair<Component, Point>> batteries = player.getShip().getComponentType(BatteryComponent.class);
            int availableBatteries = 0;
            for (MutablePair<Component, Point> battery : batteries) {
                BatteryComponent bat = (BatteryComponent) battery.getKey();
                if (bat.getAvailability() > 0) {
                    availableBatteries++;
                }
            }

            if (availableBatteries > 0) {
                buffer.writeString(startX + 4, currentY++, "✅ Batteries available: " + availableBatteries, TUIRenderer.COLOR_GREEN);
                buffer.writeString(startX + 4, currentY++, "• ACTIVATE - Use battery to defend", TUIRenderer.COLOR_WHITE);
                buffer.writeString(startX + 4, currentY++, "• PASS - Don't use battery (take damage)", TUIRenderer.COLOR_WHITE);
            } else {
                buffer.writeString(startX + 4, currentY++, "❌ No batteries available", TUIRenderer.COLOR_RED);
                buffer.writeString(startX + 4, currentY++, "You must take the meteor impact", TUIRenderer.COLOR_YELLOW);
            }
            currentY++;
        }

        if (state.isChooseShipPart() && state.getPlayerDefenseStatus(player) == 0) {
            buffer.writeString(startX + 2, currentY++, "🔧 Meteor Impact! Choose Ship Part:", TUIRenderer.COLOR_BRIGHT_RED);

            List<List<Point>> shipParts = state.getShipPart();
            if (shipParts != null && !shipParts.isEmpty()) {
                for (int i = 0; i < shipParts.size() && currentY < maxY; i++) {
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

        // Other players' status
        buffer.writeString(startX + 2, currentY++, "🚀 Other Players Status:", TUIRenderer.COLOR_CYAN);
        for (Player otherPlayer : game.getPlayers()) {
            if (!otherPlayer.equals(player) && currentY < maxY) {
                int otherStatus = state.getPlayerDefenseStatus(otherPlayer);
                boolean otherReady = state.isPlayerReady(otherPlayer);
                String statusText = otherReady ? "Ready" : getDefenseStatusText(otherStatus);
                String statusColor = otherReady ? TUIRenderer.COLOR_GREEN : getDefenseStatusColor(otherStatus);

                String playerInfo = String.format("  %s: %s", otherPlayer.getNickname(), statusText);
                buffer.writeString(startX + 4, currentY++, playerInfo, statusColor);
            }
        }

        return currentY + 1;
    }

    private String getDefenseStatusText(int status) {
        switch (status) {
            case 0: return "No Defense";
            case 1: return "Single Cannon / Battery Used";
            case 2: return "Double Cannon Available";
            default: return "Unknown";
        }
    }

    private String getDefenseStatusColor(int status) {
        switch (status) {
            case 0: return TUIRenderer.COLOR_BRIGHT_RED;
            case 1: return TUIRenderer.COLOR_BRIGHT_GREEN;
            case 2: return TUIRenderer.COLOR_BRIGHT_YELLOW;
            default: return TUIRenderer.COLOR_WHITE;
        }
    }

    @Override
    public String renderAvailableCommands() {
        return """
                activate <row> <col>        - Use battery for double cannon defense
                choose part ship <index>    - Choose ship part to keep
                pass                        - Don't use battery (take meteor damage)
                ready                       - Confirm defense choices
                quit                        - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "☄️ DEFEND BIG METEOR - Major threat incoming! ☄️";
    }
}
