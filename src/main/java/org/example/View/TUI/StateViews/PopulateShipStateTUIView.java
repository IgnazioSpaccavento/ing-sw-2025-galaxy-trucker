package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.util.List;
import java.util.stream.Collectors;

public class PopulateShipStateTUIView implements StateTUIView{
    private Game game;

    public PopulateShipStateTUIView() {
        this.game = null;
    }

    public PopulateShipStateTUIView(Game game) {
        this.game = game;
    }

    public String renderInstructions() {
        return "Populate Ship State!";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;

        // Titolo
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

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

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                chooseCabine - Change from Astronaut to an alien
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "🚀 POPULATE SHIP - Choose your crew! 🚀";
    }
}
