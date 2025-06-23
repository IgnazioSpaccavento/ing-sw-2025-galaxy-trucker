package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.awt.*;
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
        Player currentPlayer;
        if (!game.getRanking().isEmpty()) {
            currentPlayer = game.getRanking().getFirst().getKey();
        } else {
            // Debug: stampa informazioni per capire perché il ranking è vuoto
            System.out.println("DEBUG: Ranking is empty in DrawCardStateTUIView");
            System.out.println("DEBUG: Connected players: " + game.getConnectedPlayersList().size());
            System.out.println("DEBUG: Current state: " + game.getCurrState().stateToString());
            System.out.println("DEBUG: Game level: " + game.getLevel());
            System.out.println("DEBUG: Game initialized: " + game.isGameInitialized());

            // Prova a usare il primo giocatore connesso come fallback
            List<Player> connectedPlayers = game.getConnectedPlayersList();
            if (!connectedPlayers.isEmpty()) {
                currentPlayer = connectedPlayers.get(0);
                System.out.println("DEBUG: Using first connected player: " + currentPlayer.getNickname());
            } else {
                currentPlayer = new Player("non va il ranking", Color.RED, 1);
                System.out.println("DEBUG: No connected players found, using dummy player");
            }
        }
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

            // Aggiungi una riga vuota dopo tutte le navi nemiche
            currentY++;
        }

        // Comandi - sempre alla fine
        // Forza il posizionamento su righe completamente nuove
        currentY = startY + maxHeight - 6; // Posizione fissa per i comandi

        // Pulisci le righe dove verranno stampati i comandi
        for (int i = 0; i < 5; i++) {
            for (int x = 0; x < 120; x++) {
                buffer.setChar(x, currentY + i, ' ', TUIRenderer.COLOR_WHITE);
            }
        }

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
