package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.*;
import org.example.Player;
import org.example.States.Pirates.SmallCannonFireState;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.util.List;

public class SmallCannonFireStateTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public SmallCannonFireStateTUIView(Game game) {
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
        int ry = currentY;

        // Card:
        SmallCannonFireState cannonState = null;
        if (game != null && game.getCurrState() instanceof SmallCannonFireState) {
            cannonState = (SmallCannonFireState) game.getCurrState();
        }
        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 10;
        } else if (cannonState != null && cannonState.getCard() != null) {
            renderCardFromState(buffer, rightCol, ry, maxY, cannonState);
            ry += 10;
        }

        // Available commands:
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;


    }

    public void renderCardFromSnapshot(TUIScreenBuffer buffer, int col, int y, int maxY){

    }

    public void renderCardFromState(TUIScreenBuffer buffer, int col, int y, int maxY, SmallCannonFireState state){

    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                defend cannon fire
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "💥 SMALL CANNON FIRE - Defend against the attack! 💥";
    }
}
