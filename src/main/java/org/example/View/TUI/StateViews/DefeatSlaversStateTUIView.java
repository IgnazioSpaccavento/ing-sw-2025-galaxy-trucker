package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Slavers.SlaversState;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.SlaversTUIView;
import org.example.AdventureCard.Slavers;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DefeatSlaversStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public DefeatSlaversStateTUIView(Game game) {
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

        // Titolo
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Ottieni lo stato DefeatSlaversState dal game
        DefeatSlaversState defeatState = null;
        if (game != null && game.getCurrState() instanceof DefeatSlaversState) {
            defeatState = (DefeatSlaversState) game.getCurrState();
        }

        // Status della sconfitta e astronauti da rimuovere
        if (defeatState != null) {
            String statusMsg = getDefeatStatusMessage(defeatState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(startX, currentY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                currentY++; // Spazio extra
            }
        }

        // Calcola la posizione per la carta (metà destra in alto)
        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

        // Renderizza la carta Slavers se disponibile
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            AdventureCardData cardData = gameSnapshot.getSlaversCard();
            if (cardData != null && "Slavers".equals(cardData.getCardType())) {
                Slavers tempCard = new Slavers(
                        cardData.getNumLostAstronauts() != null ? cardData.getNumLostAstronauts() : 0,
                        cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                        cardData.getCredit() != null ? cardData.getCredit() : 0,
                        cardData.getCannonStrength() != null ? cardData.getCannonStrength() : 0,
                        cardData.getId(),
                        cardData.getLevel()
                );
                SlaversTUIView cardView = new SlaversTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof SlaversState) {
            DefeatSlaversState state = (DefeatSlaversState) game.getCurrState();
            Slavers card = state.getCard();
            if (card != null) {
                SlaversTUIView cardView = new SlaversTUIView();
                String cardArt = cardView.renderCard(card);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        }

        // Nave del giocatore
        if (currentY < maxY) {
            buffer.writeString(startX, currentY++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
            ShipTUIView playerShipView = new ShipTUIView(player.getShip());
            String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
            for (String line : playerShipArt) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        // Informazioni sugli astronauti da rimuovere se è il turno del giocatore
        if (defeatState != null && defeatState.isPlayerTurn(player)) {
            currentY = renderAstronautManagement(buffer, startX, currentY, maxY, defeatState, player);
        }

        // Navi Nemiche
        if (currentY < maxY && game != null) {
            buffer.writeString(startX, currentY++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
            List<Player> enemies = game.getPlayers().stream()
                    .filter(p -> !p.getNickname().equals(player.getNickname()))
                    .collect(Collectors.toList());

            for (Player enemy : enemies) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
                ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
                String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (currentY >= maxY) break;
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
                currentY++;
            }
        }

        // Comandi
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
    }

    // Metodo helper per ottenere il messaggio di status
    private String getDefeatStatusMessage(DefeatSlaversState defeatState, Player player) {
        Player currentPlayer = defeatState.getCurrentPlayerObject();

        if (currentPlayer != null && currentPlayer.equals(player)) {
            int astronautsToRemove = defeatState.getLostAstronauts();
            int removedAstronauts = defeatState.getRemovedAstronauts();
            int remaining = astronautsToRemove - removedAstronauts;
            return String.format("💀 YOUR TURN: Remove %d more astronaut(s) captured by slavers! (%d/%d removed)",
                    remaining, removedAstronauts, astronautsToRemove);
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to manage astronaut losses...";
        }
        return "";
    }

    // Metodo per renderizzare la gestione degli astronauti
    private int renderAstronautManagement(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                          DefeatSlaversState defeatState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "💀 Slavers Defeat - Astronaut Losses:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        // Informazioni sugli astronauti da rimuovere
        int astronautsToRemove = defeatState.getLostAstronauts();
        int removedAstronauts = defeatState.getRemovedAstronauts();
        int remaining = astronautsToRemove - removedAstronauts;

        buffer.writeString(startX + 2, currentY++, "👥 Astronaut Management:", TUIRenderer.COLOR_CYAN);
        buffer.writeString(startX + 4, currentY++, String.format("Total to remove: %d", astronautsToRemove), TUIRenderer.COLOR_RED);
        buffer.writeString(startX + 4, currentY++, String.format("Already removed: %d", removedAstronauts), TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, String.format("Remaining to remove: %d", remaining),
                remaining > 0 ? TUIRenderer.COLOR_BRIGHT_RED : TUIRenderer.COLOR_BRIGHT_GREEN);
        currentY++;

        // Cabine disponibili
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        if (!cabins.isEmpty()) {
            buffer.writeString(startX + 2, currentY++, "🏠 Available Cabins:", TUIRenderer.COLOR_CYAN);
            int totalAstronauts = 0;

            for (int i = 0; i < cabins.size() && currentY < maxY; i++) {
                Cabine cabin = (Cabine) cabins.get(i).getKey();
                Point pos = cabins.get(i).getValue();
                int astronauts = cabin.getNumAstronauts();
                totalAstronauts += astronauts;

                String specialNote = "";
                if (cabin.hasBrownAlien()) specialNote += " +Brown";
                if (cabin.hasPurpleAlien()) specialNote += " +Purple";

                String cabinInfo = String.format("  %d. Cabin at (%d,%d) - Astronauts: %d/2%s",
                        i, pos.x, pos.y, astronauts, specialNote);

                String color = astronauts > 0 ? TUIRenderer.COLOR_WHITE : TUIRenderer.COLOR_BRIGHT_BLACK;
                buffer.writeString(startX + 4, currentY++, cabinInfo, color);
            }

            currentY++;
            buffer.writeString(startX + 4, currentY++, String.format("Total Astronauts on Ship: %d", totalAstronauts),
                    totalAstronauts > remaining ? TUIRenderer.COLOR_GREEN : TUIRenderer.COLOR_RED);
        } else {
            buffer.writeString(startX + 2, currentY++, "No cabins available", TUIRenderer.COLOR_RED);
        }
        currentY++;

        // Note operative
        buffer.writeString(startX + 2, currentY++, "💡 Instructions:", TUIRenderer.COLOR_YELLOW);
        buffer.writeString(startX + 4, currentY++, "• Remove astronauts from cabins with 'remove astronaut <cabin_index>'", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Add back astronauts with 'add astronaut <cabin_index>' if needed", TUIRenderer.COLOR_WHITE);
        buffer.writeString(startX + 4, currentY++, "• Use 'ready' when you've removed exactly the required number", TUIRenderer.COLOR_WHITE);

        if (remaining > 0) {
            currentY++;
            buffer.writeString(startX + 4, currentY++, "⚠️ You must remove exactly the required astronauts before confirming!", TUIRenderer.COLOR_BRIGHT_RED);
        }

        return currentY + 1;
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                remove astronaut <cabin_index> - Remove astronaut from cabin
                add astronaut <cabin_index> - Add astronaut back to cabin
                ready - Confirm astronaut losses to slavers
                """;
    }

    @Override
    public String getStateTitle() {
        return "💀 DEFEAT BY SLAVERS - Astronaut losses! 💀";
    }
}