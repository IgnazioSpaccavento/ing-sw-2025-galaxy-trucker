package org.example.View.TUI.StateViews;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.AbandonedShipTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class RemoveAstronautStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private AbandonedShip card;

    public RemoveAstronautStateTUIView() {
        // Costruttore senza parametri
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            System.out.println("ERRORE: GameSnapshot non disponibile per RemoveAstronautStateTUIView");
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Colonna sinistra - Navi
        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;

        // Nave del giocatore
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        // Navi nemiche
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String nickname = entry.getKey();
                PlayerShipData playerData = entry.getValue();
                
                // Non mostrare la nave del giocatore corrente
                if (nickname.equals(player.getNickname())) {
                    continue;
                }
                
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                renderCompactEnemyShipFromData(buffer, leftCol, y, maxY, nickname, playerData);
                y += 4; // Spazio per la nave nemica
            }
        }

        // Dettagli nave
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra - Carta e Info
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        // Carta Abandoned Ship
        if (gameSnapshot.getAbandonedShipCard() != null) {
            card = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }

        // Comandi disponibili
        ry += 5;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Enhanced information display
        Player playerWhoChose = gameSnapshot.getPlayerWhoChose();
        if (playerWhoChose != null) {
            buffer.writeString(rightCol, ry++, String.format("Mission Commander: %s", playerWhoChose.getNickname()), TUIRenderer.COLOR_BRIGHT_CYAN);
        }

        String statusMsg = getMissionStatusMessage(player);
        if (!statusMsg.isEmpty()) {
            buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
            ry++;
        }

        String msg = getTurnStatusMessage(player);
        if (!msg.isEmpty()) {
            buffer.writeString(rightCol, ry++, msg, TUIRenderer.COLOR_BRIGHT_CYAN);
        }
        ry++;

        // Add persistent cabin selection information
        ry = renderAstronautSelectionInfo(buffer, rightCol, ry, maxY, player);

        // Add recent actions for persistence
        ry = renderRecentActions(buffer, rightCol, ry, maxY);

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private void renderCompactEnemyShipFromData(TUIScreenBuffer buffer, int x, int y, int maxY, String nickname, PlayerShipData playerData) {
        if (y >= maxY) return;
        
        buffer.writeString(x, y++, "   🚀 " + nickname + " (" + playerData.getPlayerColor() + ")", TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      💰 Credits: " + playerData.getCredit(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      👨‍🚀 Astronauts: " + playerData.getNumAstronaut(), TUIRenderer.COLOR_WHITE);
        buffer.writeString(x, y++, "      🔌 Exposed Connectors: " + playerData.getExposedConnectors(), TUIRenderer.COLOR_WHITE);
    }

    private String getMissionStatusMessage(Player player) {
        Player landingPlayer = gameSnapshot.getPlayerWhoChose();
        int removed = gameSnapshot.getRemovedAstros();
        int needed = card != null ? card.getNumNeededAstronaut() : 0;

        if (landingPlayer != null && player.equals(landingPlayer)) {
            return String.format("✅ Mission Progress: (%d/%d) astronauts selected!", removed, needed);
        } else if (landingPlayer != null && !player.equals(landingPlayer)) {
            return String.format("⏳ %s is removing astronauts (%d/%d)", landingPlayer.getNickname(), removed, needed);
        }
        return "";
    }

    private String getTurnStatusMessage(Player player) {
        Player currentPlayer = gameSnapshot.getCurrentPlayer();
        if (currentPlayer != null) {
            if (currentPlayer.getNickname().equals(player.getNickname())) {
                return "🚀 YOUR TURN: Select astronauts for the mission!";
            } else {
                return String.format("❌ %s's turn!", currentPlayer.getNickname());
            }
        }
        return "";
    }

    private int renderAstronautSelectionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 10) return currentY;

        Player missionCommander = gameSnapshot.getPlayerWhoChose();
        if (missionCommander != null && missionCommander.getNickname().equals(player.getNickname())) {
            buffer.writeString(startX, currentY++, "🏠 Your Cabins:", TUIRenderer.COLOR_BRIGHT_CYAN);

            List<MutablePair<Component, Point>> cabines = missionCommander.getShip().getComponentType(Cabine.class);
            HashMap<Cabine, Integer> astroCabine = gameSnapshot.getAstroCabine();
            for (MutablePair<Component, Point> c : cabines) {
                int x = c.getValue().x;
                int y = c.getValue().y;
                String cabinInfo = String.format("Cabin %d [%d,%d]: %d astronauts", x, y);

                buffer.writeString(startX + 2, currentY++, cabinInfo, TUIRenderer.COLOR_WHITE);
            }

            currentY++;

            // Show progress persistently
            if (card != null) {
                int removed = gameSnapshot.getRemovedAstros();
                int needed = card.getNumNeededAstronaut();

                buffer.writeString(startX, currentY++, "📊 Selection Progress:", TUIRenderer.COLOR_BRIGHT_CYAN);
                buffer.writeString(startX + 2, currentY++,
                        String.format("Selected: %d/%d astronauts", removed, needed),
                        TUIRenderer.COLOR_WHITE);

                if (removed < needed) {
                    buffer.writeString(startX + 2, currentY++,
                            String.format("⚠️ Need %d more astronauts", needed - removed),
                            TUIRenderer.COLOR_YELLOW);
                } else if (removed == needed) {
                    buffer.writeString(startX + 2, currentY++,
                            "✅ Ready to confirm mission!",
                            TUIRenderer.COLOR_BRIGHT_GREEN);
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
                case "chooseCabine":
                    actionText = String.format("%s selected/deselected astronaut", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                case "confirmAstronautRemoval":
                    actionText = String.format("%s completed the mission!", lastActionPlayer);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_BRIGHT_GREEN);
                    break;
                default:
                    actionText = String.format("%s: %s", lastActionPlayer, lastAction);
                    buffer.writeString(startX + 2, currentY++, actionText, TUIRenderer.COLOR_WHITE);
            }
        }

        return currentY + 1;
    }

    private AbandonedShip renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedShipCard();
        AbandonedShip tempCard = null;
        if (cardData != null && "AbandonedShip".equals(cardData.getCardType())) {
            tempCard = new AbandonedShip(
                    cardData.getNumNeededAstronaut() != null ? cardData.getNumNeededAstronaut() : 0,
                    cardData.getReward() != null ? cardData.getReward() : 0,
                    cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                    cardData.getId(),
                    cardData.getLevel()
            );
            AbandonedShipTUIView cardView = new AbandonedShipTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        }
        return tempCard;
    }

    public String renderAvailableCommands() {
        return """
                quit                            - Exit the game
                choose cabine <row> <col>       - Select/deselect astronaut from cabin
                ready                           - Confirm astronaut removal and complete mission
                """;
    }

    @Override
    public String getStateTitle() {
        return "👨‍🚀 REMOVE ASTRONAUT 👨‍🚀";
    }
}