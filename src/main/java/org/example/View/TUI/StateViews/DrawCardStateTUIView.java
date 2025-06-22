package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.util.List;
import java.util.stream.Collectors;

public class DrawCardStateTUIView implements StateTUIView {

    private final Game game;

    public DrawCardStateTUIView(Game game) {
        this.game = game;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1; // Aggiungo un po' di spazio per assicurarmi che il titolo sia visibile
        int startX = 2; // Margine sinistro per tutto il contenuto
        int maxY = startY + maxHeight - 5; // Lascia spazio per i comandi

        // Titolo
        buffer.writeString(startX, currentY++, this.getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Info Turno
        Player currentPlayer = game.getRanking().isEmpty() ? player : game.getRanking().getFirst().getKey();
        buffer.writeString(startX, currentY++, "It's " + currentPlayer.getNickname() + "'s turn.", TUIRenderer.COLOR_WHITE);
        currentY += 2;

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
        if (currentY < maxY) {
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

        // Comandi - sempre alla fine
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (command.contains("draw card")) {
                if (player.getNickname().equals(currentPlayer.getNickname())) {
                    buffer.writeString(startX + 2, currentY++, command, TUIRenderer.COLOR_GREEN);
                } else {
                    buffer.writeString(startX + 2, currentY++, command + " (not your turn)", TUIRenderer.COLOR_BRIGHT_BLACK);
                }
            } else if (!command.trim().isEmpty()){
                buffer.writeString(startX + 2, currentY++, command, TUIRenderer.COLOR_WHITE);
            }
        }
    }

    @Override
    public String renderAvailableCommands() {
        return "draw card - Draws a card from the deck (only the leader can do that)\n" +
               "pass - Forfeit and leave the game.\n"+
                "quit - Disconnect from the server";
    }

    @Override
    public String getStateTitle() {
        return "--- DRAW CARD PHASE ---";
    }
}
