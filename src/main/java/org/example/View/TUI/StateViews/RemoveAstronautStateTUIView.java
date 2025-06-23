package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.AbandonedShip.AbandonedShipState;
import org.example.States.AbandonedShip.RemoveAstronautState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.AbandonedShipTUIView;
import org.example.AdventureCard.AbandonedShip;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class RemoveAstronautStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public RemoveAstronautStateTUIView(Game game) {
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
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(Collectors.toList());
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

        RemoveAstronautState removeState = null;
        if(game != null && game.getCurrState() instanceof RemoveAstronautState)
            removeState = (RemoveAstronautState) game.getCurrState();

        // Carta Abandoned Ship
        if (gameSnapshot != null && gameSnapshot.getAbandonedShipCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }
        else if (removeState != null && removeState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, removeState.getCard());
            ry += 12;
        }

        // Comandi disponibili
        ry++;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // Stato attuale
        if (removeState != null) {
            String statusMsg = getMissionStatusMessage(removeState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderMissionInfo(buffer, rightCol, ry, maxY, removeState, player);
        }
    }

    private String getMissionStatusMessage(RemoveAstronautState removeState, Player player) {
        try {
            Player landingPlayer = removeState.getPlayerWhoChose();
            int removed = removeState.getAstronautRemoved();
            int needed = removeState.getAstronautNeeded();

            if (landingPlayer != null && landingPlayer.equals(player)) {
                if (removeState.isRemovalComplete()) {
                    return "✅ Ready to confirm removal! (" + removed + "/" + needed + " selected)";
                } else {
                    int remaining = needed - removed;
                    return "🎯 Select " + remaining + " more astronaut(s) to remove (" + removed + "/" + needed + ")";
                }
            } else if (landingPlayer != null) {
                return "⏳ " + landingPlayer.getNickname() + " is removing astronauts (" + removed + "/" + needed + ")";
            }
        } catch (Exception e) {
            return "👨‍🚀 Astronaut removal in progress...";
        }
        return "";
    }

    private int renderMissionInfo(TUIScreenBuffer buffer, int startX, int currentY, int maxY, RemoveAstronautState removeState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🚀 Abandoned Ship Mission:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sulla missione
        AbandonedShip card = removeState.getCard();
        Player landingPlayer = removeState.getPlayerWhoChose();

        if (landingPlayer != null) {
            buffer.writeString(startX + 2, currentY++, String.format("Mission Leader: %s", landingPlayer.getNickname()), TUIRenderer.COLOR_BRIGHT_GREEN);
        }

        if (card != null) {
            buffer.writeString(startX + 2, currentY++, "📋 Mission Details:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, String.format("Astronauts to remove: %d", card.getNumNeededAstronaut()), TUIRenderer.COLOR_WHITE);
            buffer.writeString(startX + 4, currentY++, String.format("Mission reward: %d credits", card.getReward()), TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 4, currentY++, String.format("Days lost: %d", card.getLostDays()), TUIRenderer.COLOR_RED);
            currentY++;
        }

        // Progresso rimozione
        int removed = removeState.getAstronautRemoved();
        int needed = removeState.getAstronautNeeded();
        String progressColor = removed >= needed ? TUIRenderer.COLOR_BRIGHT_GREEN : TUIRenderer.COLOR_YELLOW;

        buffer.writeString(startX + 2, currentY++, "🎯 Mission Progress:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, String.format("Astronauts removed: %d/%d", removed, needed), progressColor);
        currentY++;

        // Informazioni specifiche per il giocatore
        if (landingPlayer != null && landingPlayer.equals(player)) {
            currentY = renderPlayerCabins(buffer, startX, currentY, maxY, removeState, player);
        } else {
            buffer.writeString(startX + 2, currentY++, "⏳ Waiting for mission leader to complete removal", TUIRenderer.COLOR_BRIGHT_BLACK);
        }

        return currentY;
    }

    private int renderPlayerCabins(TUIScreenBuffer buffer, int startX, int currentY, int maxY, RemoveAstronautState removeState, Player player) {
        if (currentY >= maxY - 10) return currentY;

        buffer.writeString(startX + 2, currentY++, "🏠 Your Cabins and Astronaut Selection:", TUIRenderer.COLOR_CYAN);

        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        HashMap<Cabine, Integer> tempSelections = removeState.getTempAstronauts();

        if (cabins.isEmpty()) {
            buffer.writeString(startX + 4, currentY++, "• No cabins on your ship", TUIRenderer.COLOR_BRIGHT_BLACK);
        } else {
            for (int i = 0; i < cabins.size() && currentY < maxY - 3; i++) {
                Cabine cabin = (Cabine) cabins.get(i).getKey();
                Point position = cabins.get(i).getValue();

                int totalAstronauts = cabin.getNumAstronauts();
                int selectedForRemoval = tempSelections.getOrDefault(cabin, 0);
                int remaining = totalAstronauts - selectedForRemoval;

                String cabinInfo = String.format("Cabin %d at (%d,%d):", i + 1, position.x, position.y);
                buffer.writeString(startX + 4, currentY++, cabinInfo, TUIRenderer.COLOR_WHITE);

                String astronautInfo;
                String statusColor;
                if (selectedForRemoval > 0) {
                    astronautInfo = String.format("  Astronauts: %d total, %d selected for removal, %d remaining",
                            totalAstronauts, selectedForRemoval, remaining);
                    statusColor = TUIRenderer.COLOR_RED;
                } else {
                    astronautInfo = String.format("  Astronauts: %d total (none selected)", totalAstronauts);
                    statusColor = TUIRenderer.COLOR_BRIGHT_WHITE;
                }

                buffer.writeString(startX + 4, currentY++, astronautInfo, statusColor);

                // Indicazione se la cabina può essere selezionata
                if (totalAstronauts > 0) {
                    if (selectedForRemoval < totalAstronauts) {
                        buffer.writeString(startX + 6, currentY++, "→ Click to select astronaut for mission", TUIRenderer.COLOR_GREEN);
                    } else {
                        buffer.writeString(startX + 6, currentY++, "→ Click to deselect all astronauts", TUIRenderer.COLOR_YELLOW);
                    }
                } else {
                    buffer.writeString(startX + 6, currentY++, "→ No astronauts available", TUIRenderer.COLOR_BRIGHT_BLACK);
                }

                if (i < cabins.size() - 1) currentY++; // Spazio tra cabine
            }
        }

        currentY++;

        // Istruzioni per il completamento
        if (removeState.isRemovalComplete()) {
            buffer.writeString(startX + 2, currentY++, "✅ Selection Complete:", TUIRenderer.COLOR_BRIGHT_GREEN);
            buffer.writeString(startX + 4, currentY++, "• Use 'ready' to confirm and complete the mission", TUIRenderer.COLOR_BRIGHT_GREEN);
        } else {
            int remaining = removeState.getAstronautNeeded() - removeState.getAstronautRemoved();
            buffer.writeString(startX + 2, currentY++, "📝 Instructions:", TUIRenderer.COLOR_CYAN);
            buffer.writeString(startX + 4, currentY++, "• Use 'choose cabin <cabin_index>' to select/deselect astronauts", TUIRenderer.COLOR_GREEN);
            buffer.writeString(startX + 4, currentY++, String.format("• Select %d more astronaut(s) to complete the mission", remaining), TUIRenderer.COLOR_YELLOW);
        }

        return currentY + 1;
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getAbandonedShipCard();
        if (cardData != null && "AbandonedShip".equals(cardData.getCardType())) {
            AbandonedShip tempCard = new AbandonedShip(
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
    }

    private void renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, AbandonedShip card) {
        if(card != null){
            AbandonedShipTUIView cardView = new AbandonedShipTUIView();
            String cardArt = cardView.renderCard(card);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_BRIGHT_CYAN);
            }
        } else {
            buffer.writeString(cardStartX, cardStartY, "🚀 Abandoned Ship Card", TUIRenderer.COLOR_BRIGHT_CYAN);
        }
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose cabin <cabin_index> - Select/deselect astronaut from cabin
                ready - Confirm astronaut removal and complete mission
                """;
    }

    @Override
    public String getStateTitle() {
        return "👨‍🚀 REMOVE ASTRONAUT - Complete the abandoned ship mission! 👨‍🚀";
    }
}