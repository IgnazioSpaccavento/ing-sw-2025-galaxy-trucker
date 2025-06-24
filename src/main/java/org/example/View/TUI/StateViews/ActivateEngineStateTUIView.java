package org.example.View.TUI.StateViews;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.OpenSpace.ActivateEngineState;
import org.example.States.Pirates.SmallCannonFireState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.OpenSpaceTUIView;
import org.example.AdventureCard.OpenSpace;
import org.example.View.TUI.TUIView;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ActivateEngineStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;
    private OpenSpace card;

    public ActivateEngineStateTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(org.example.Network.DTO.GameStateSnapshot gameSnapshot) {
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
            renderActivationMessage(buffer, player, rightCol, ry++);
        }
    }

    private void renderActivationMessage(TUIScreenBuffer buffer, Player player, int currX, int currY){
        Map<Player, Integer> enginePower = gameSnapshot.getEnginePowerMap();
        String terminalPlayer = player.getNickname();
        for(Player p : enginePower.keySet()){
            String nickname = p.getNickname();
            int power = enginePower.get(p);
            if(nickname.equals(terminalPlayer)){
                buffer.writeString(currX, currY, String.format("🚀  YOU currently have %d engine power!", power), TUIRenderer.COLOR_BRIGHT_GREEN);
            }
            else buffer.writeString(currX, currY, String.format("🚀  %s currently has %d engine power!", nickname, power), TUIRenderer.COLOR_BRIGHT_BLUE);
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
                qui                               - Exit the game
                choose double engine <row> <col>  - Choose a double engine and the battery component
                choose battery <row> <col>        - Choose a battery component
                ready                             - Activate engines and go straight on
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚂 ACTIVATE ENGINE - Power up your ship! 🚂";
    }

}
