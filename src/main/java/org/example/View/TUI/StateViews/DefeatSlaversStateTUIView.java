package org.example.View.TUI.StateViews;

import org.example.AdventureCard.Smugglers;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Slavers.SlaversState;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.States.Smugglers.DeclareCannonPowerState;
import org.example.View.TUI.AdventureCardViews.SmugglersTUIView;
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
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = currentY;

        DefeatSlaversState defeatState = null;
        if(game != null && game.getCurrState() instanceof DefeatSlaversState)
            defeatState = (DefeatSlaversState) game.getCurrState();

        int cardHeight = 0;
        if (gameSnapshot != null && gameSnapshot.getSlaversCard() != null) {
            cardHeight = renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += cardHeight;
        }
        else if (defeatState != null && defeatState.getCard() != null) {
            cardHeight = renderCardFromState(buffer, rightCol, ry, maxY, defeatState);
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
        if (defeatState != null) {
            Player currentPlayer = defeatState.getCurrentPlayerObject();
            if (currentPlayer != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + currentPlayer.getNickname() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        } else if (gameSnapshot != null && "DefeatSlaversState".equals(gameSnapshot.getStateName())) {
            // Multiplayer: use lastActionPlayer for turn indicator
            if (gameSnapshot.getLastActionPlayer() != null) {
                buffer.writeString(rightCol, ry++, "🎯 " + gameSnapshot.getLastActionPlayer() + "'s turn", TUIRenderer.COLOR_BRIGHT_YELLOW);
                ry++;
            }
        }

        // Info di stato (statusMsg, astronaut management)
        if (defeatState != null) {
            String statusMsg = getDefeatStatusMessage(defeatState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(rightCol, ry++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                ry++;
            }
            ry = renderAstronautManagement(buffer, rightCol, ry, maxY, defeatState, player);
        }
    }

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

    public int renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY){
        AdventureCardData cardData = gameSnapshot.getSlaversCard();
        if (cardData != null && "Slavers".equals(cardData.getCardType())) {
            Smugglers tempCard = new Smugglers(
                    cardData.getLostCargo(),
                    cardData.getLostDays(),
                    cardData.getCargos(),
                    cardData.getCannonStrength(),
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

    public int renderCardFromState(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY, DefeatSlaversState state){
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
