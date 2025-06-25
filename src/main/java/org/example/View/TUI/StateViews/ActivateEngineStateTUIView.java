package org.example.View.TUI.StateViews;

import java.util.List;
import java.util.Map;

import org.example.AdventureCard.OpenSpace;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.View.TUI.AdventureCardViews.OpenSpaceTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ActivateEngineStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;
    private OpenSpace card;

    public ActivateEngineStateTUIView() {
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

        // Left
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
        // Ottiene i dati delle navi degli altri giocatori dal gameSnapshot
        if (gameSnapshot != null && gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String nickname = entry.getKey();
                PlayerShipData shipData = entry.getValue();
                
                if (!nickname.equals(player.getNickname())) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, nickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                    // Renderizza informazioni compatte sulla nave del nemico
                    String[] enemyShipInfo = renderCompactEnemyShipFromData(shipData).split("\\r?\\n");
                    for (String line : enemyShipInfo) {
                        if (y >= maxY) break;
                        buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                    }
                    y++;
                }
            }
        }

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Right
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        if (gameSnapshot != null && gameSnapshot.getOpenSpaceCard() != null) {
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
            renderActivationMessage(buffer, player, rightCol - 7, ry++);
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String renderCompactEnemyShipFromData(PlayerShipData shipData) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  Credits: %d, Astronauts: %d\n", shipData.getCredit(), shipData.getNumAstronaut()));
        sb.append(String.format("  Exposed Connectors: %d", shipData.getExposedConnectors()));
        return sb.toString();
    }

    private void renderActivationMessage(TUIScreenBuffer buffer, Player player, int currX, int currY){
        Map<String, Integer> enginePowerByName = gameSnapshot.getEnginePowerByName();
        String terminalPlayer = player.getNickname();

        if (enginePowerByName == null || enginePowerByName.isEmpty()) {
            Map<Player, Integer> enginePower = gameSnapshot.getEnginePowerMap();
            if (enginePower == null || enginePower.isEmpty()) return;

            buffer.writeString(currX, currY++, "🚀 ENGINE POWER STATUS:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currY++;

            for(Player p : enginePower.keySet()){
                String nickname = p.getNickname();
                int power = enginePower.get(p);

                if(nickname.equals(terminalPlayer)){
                    buffer.writeString(currX, currY++, String.format("  YOU: %d engine power", power), TUIRenderer.COLOR_BRIGHT_GREEN);
                } else {
                    buffer.writeString(currX, currY++, String.format("  %s: %d engine power", nickname, power), TUIRenderer.COLOR_BRIGHT_BLUE);
                }
            }
            return;
        }

        buffer.writeString(currX, currY++, "🚀 ENGINE POWER STATUS:", TUIRenderer.COLOR_BRIGHT_CYAN);
        currY++;

        List<String> readyPlayers = gameSnapshot.getReadyPlayers();
        List<String> eliminatedPlayers = gameSnapshot.getEliminatedPlayers();

        for(Map.Entry<String, Integer> entry : enginePowerByName.entrySet()){
            String nickname = entry.getKey();
            int power = entry.getValue();

            String status = "";
            String color = TUIRenderer.COLOR_WHITE;

            if (eliminatedPlayers != null && eliminatedPlayers.contains(nickname)) {
                status = " [ELIMINATED]";
                color = TUIRenderer.COLOR_BRIGHT_RED;
            } else if (readyPlayers != null && readyPlayers.contains(nickname)) {
                status = " [READY]";
                color = TUIRenderer.COLOR_BRIGHT_GREEN;
            } else {
                status = " [CHOOSING]";
                color = TUIRenderer.COLOR_BRIGHT_YELLOW;
            }

            if(nickname.equals(terminalPlayer)){
                buffer.writeString(currX, currY++, String.format("  YOU: %d engine power%s", power, status), color);
            } else {
                buffer.writeString(currX, currY++, String.format("  %s: %d engine power%s", nickname, power, status), color);
            }
        }
    }

    private OpenSpace renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getOpenSpaceCard();
        OpenSpace tempCard = null;

        if(cardData != null && "OpenSpace".equals(cardData.getCardType())){
            tempCard = new OpenSpace(cardData.getId(), cardData.getLevel());
        }

        OpenSpaceTUIView cardView = new OpenSpaceTUIView();
        String cardArt = cardView.renderCard(tempCard);
        String[] cardLines = cardArt.split("\\r?\\n");
        for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
            buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
        }

        return tempCard;
    }

    public String renderAvailableCommands() {
        return """
                choose double engine <row> <col>  - Choose a double engine and the battery component
                choose battery <row> <col>        - Choose a battery component
                ready                             - Finish
                quit                              - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚂 ACTIVATE YOUR ENGINES 🚂";
    }

}
